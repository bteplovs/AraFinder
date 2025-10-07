package service.weather;

import ai.onnxruntime.OrtException;
import data.model.Point;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.weather.DTO.OneHourIntervalDTO;
import service.weather.DTO.ThreeHourIntervalDTO;

/**
 * Service class acts as a coordinator for fetching the data from {@link OpenWeatherMapClient} and processing it.
 * Uses a client to get raw data and then transforms it into a clean, usable format.
 */
public class WeatherService {

    private static final Logger logger = LogManager.getLogger(WeatherService.class);
    private final OpenWeatherMapClient weatherClient;
    private AlpineModelService alpineModelService;

    /**
     * Constructs a new WeatherService
     * @param weatherClient The client used to fetch the data from OpenWeatherMap API
     */
    public WeatherService(OpenWeatherMapClient weatherClient) {
        this.weatherClient = weatherClient;
    }

    /**
     * Gets the five-day weather forecast for a location (Point)
     *
     * @param point the point to get weather data for
     * @return A list of {@link DailyWeatherSummary} objects, one per day. If API call fails, falls back to empty list
     */
    public List<DailyWeatherSummary> getFiveDayThreeHourForecast(Point point) {
        try {
            ThreeHourIntervalDTO response =
                    weatherClient.fetchForecastData(point.getLatitude(), point.getLongitude());

            ForecastAnalyser forecastAnalyser = new ForecastAnalyser();

            // Use analyser for core aggregation
            List<WeatherForecast> forecasts = parseThreeHourApiResponse(response);
            List<DailyWeatherSummary> summary = forecastAnalyser.summaryDaily(forecasts);

            LocalDateTime sunrise =
                    (response.city != null) ? toNZDateTime(response.city.sunrise) : null;
            LocalDateTime sunset =
                    (response.city != null) ? toNZDateTime(response.city.sunset) : null;

            // Rebuild summaries with sunrise/sunset attached
            return summary.stream()
                    .map(
                            s ->
                                    new DailyWeatherSummary.Builder()
                                            .date(s.getDate())
                                            .minTemp(s.getMinTemp())
                                            .maxTemp(s.getMaxTemp())
                                            .totalRain(s.getTotalRain())
                                            .totalSnow(s.getTotalSnow())
                                            .averageHumidity(s.getAverageHumidity())
                                            .averagePressure(s.getAveragePressure())
                                            .dominantCondition(s.getDominantCondition())
                                            .dominantIcon(s.getDominantIcon())
                                            .averageWindSpeed(s.getAverageWindSpeed())
                                            .averageWindDirection(s.getAverageWindDirection())
                                            .intervals(s.getIntervals())
                                            .visibility(s.getVisibility())
                                            .sunrise(sunrise)
                                            .sunset(sunset)
                                            .build())
                    .toList();

        } catch (Exception e) {
            logger.error("Failed to fetch or parse weather data for location = {}", point, e);
            return Collections.emptyList();
        }
    }

    /**
     * Gets the five-day weather forecast for a location (Point)
     *
     * @param point the point to get weather data for
     * @param clock for ensuring correct steps
     * @return A list of {@link WeatherForecast} objects, one per hour
     */
    public List<WeatherForecast> getPastWeekHourlySteps(Point point, Clock clock) {
        try {
            Instant endUtc = Instant.now(clock).truncatedTo(ChronoUnit.HOURS);
            Instant startUtc = endUtc.minus(Duration.ofHours(168));

            OneHourIntervalDTO response =
                    weatherClient.fetchHistoryData(
                            point.getLatitude(), point.getLongitude(), startUtc);

            List<WeatherForecast> hourly = parseHourlyApiResponse(response);
            assertContiguousSteps(hourly);

            return hourly;
        } catch (Exception e) {
            logger.error("Failed to fetch or parse weather data for location = {}", point, e);
            return Collections.emptyList();
        }
    }

    /**
     * Parses the raw {@link ThreeHourIntervalDTO} from the API and transforms into list of {@link WeatherForecast} objects
     *
     * @param response the raw {@link ThreeHourIntervalDTO} object deserialized from the APIs JSON response
     * @return A sorted list of {@link WeatherForecast} objects for the next five days
     */
    private List<WeatherForecast> parseThreeHourApiResponse(ThreeHourIntervalDTO response) {

        if (response == null || response.list == null || response.list.isEmpty()) {
            logger.warn("Empty or invalid API response received");
            return Collections.emptyList();
        }

        return response.list.stream()
                .filter(
                        data ->
                                data.main != null
                                        && data.wind != null
                                        && data.clouds != null
                                        && data.weather != null
                                        && !data.weather.isEmpty())
                .map(
                        data -> {
                            ThreeHourIntervalDTO.Weather weatherData = data.weather.getFirst();
                            double rainAmount = (data.rain != null) ? data.rain.threeHour : 0.0;
                            double snowAmount = (data.snow != null) ? data.snow.threeHour : 0.0;

                            ZoneId nzZone = ZoneId.of("Pacific/Auckland");
                            LocalDateTime dateTime =
                                    Instant.ofEpochSecond(data.dt).atZone(nzZone).toLocalDateTime();

                            return new WeatherForecast(
                                    dateTime.toLocalDate(),
                                    dateTime,
                                    data.main.temp,
                                    data.main.tempMin,
                                    data.main.tempMax,
                                    data.main.feelsLike,
                                    data.main.humidity,
                                    data.main.pressure,
                                    data.wind.speed * 3.6,
                                    data.wind.deg,
                                    weatherData.description,
                                    weatherData.icon,
                                    data.pop * 100,
                                    rainAmount,
                                    snowAmount,
                                    data.clouds.all,
                                    data.visibility);
                        })
                .collect(Collectors.toList());
    }

    /**
     * Parses the raw {@link OneHourIntervalDTO} from the API and transforms into list of {@link WeatherForecast} objects
     *
     * @param response the raw {@link OneHourIntervalDTO object deserialized from the APIs JSON response
     * @return A sorted list of {@link WeatherForecast} objects for the 168 steps
     */
    private List<WeatherForecast> parseHourlyApiResponse(OneHourIntervalDTO response) {

        if (response == null || response.list == null || response.list.isEmpty()) {
            logger.warn("Empty or invalid API response received");
            return Collections.emptyList();
        }

        return response.list.stream()
                .filter(
                        data ->
                                data.main != null
                                        && data.wind != null
                                        && data.clouds != null
                                        && data.weather != null
                                        && !data.weather.isEmpty())
                .sorted(Comparator.comparingLong(d -> d.dt))
                .map(
                        data -> {
                            OneHourIntervalDTO.Weather weatherData = data.weather.getFirst();
                            double rainAmount = (data.rain != null) ? data.rain.oneHour : 0.0;
                            double snowAmount = (data.snow != null) ? data.snow.oneHour : 0.0;

                            ZoneId nzZone = ZoneId.of("Pacific/Auckland");
                            LocalDateTime dateTime =
                                    Instant.ofEpochSecond(data.dt).atZone(nzZone).toLocalDateTime();

                            return new WeatherForecast(
                                    dateTime.toLocalDate(),
                                    dateTime,
                                    data.main.temp,
                                    data.main.tempMin,
                                    data.main.tempMax,
                                    data.main.feelsLike,
                                    data.main.humidity,
                                    data.main.pressure,
                                    data.wind.speed * 3.6,
                                    data.wind.deg,
                                    weatherData.description,
                                    weatherData.icon,
                                    0.0, // no POP in history
                                    rainAmount,
                                    snowAmount,
                                    data.clouds.all,
                                    data.visibility);
                        })
                .collect(Collectors.toList());
    }

    public float[] runModel(Point point, Clock clock) throws OrtException {
        var hourly = getPastWeekHourlySteps(point, clock);
        return alpineModelService.predict(
                hourly, point.getLatitude(), point.getLongitude(), 0.0); // TODO: elevation
    }

    /**
     * Converts epochSeconds to NZ Date Time
     * @param epochSeconds the epochSeconds passed
     * @return NZ Date Time
     */
    private LocalDateTime toNZDateTime(long epochSeconds) {
        return (epochSeconds > 0)
                ? Instant.ofEpochSecond(epochSeconds)
                        .atZone(ZoneId.of("Pacific/Auckland"))
                        .toLocalDateTime()
                : null;
    }

    /**
     * For verifying correct length for model input
     * @param list a list to test
     */
    private void assertContiguousSteps(List<WeatherForecast> list) {
        if (list.size() != 168) {
            throw new IllegalStateException("Expected 168 weather data but got " + list.size());
        }
        list.sort(Comparator.comparing(WeatherForecast::getDateTime));

        for (int i = 1; i < list.size(); i++) {
            long hr =
                    Duration.between(list.get(i).getDateTime(), list.get(i - 1).getDateTime())
                            .toHours();
            if (hr != 1) {
                throw new IllegalStateException("Gap at " + list.get(i - 1).getDateTime());
            }
        }
    }
}
