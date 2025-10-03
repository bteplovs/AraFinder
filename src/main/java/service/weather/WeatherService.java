package service.weather;

import data.model.Point;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Service class acts as a coordinator for fetching the data from {@link OpenWeatherMapClient} and processing it.
 * Uses a client to get raw data and then transforms it into a clean, usable format.
 */
public class WeatherService {

    private static final Logger logger = LogManager.getLogger(WeatherService.class);
    private final OpenWeatherMapClient weatherClient;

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
     * @return A list of {@link DailyWeatherSummary} objects, one per day. If Api call fails, falls back to empty list
     */
    public List<DailyWeatherSummary> getFiveDayThreeHourForecast(Point point) {
        try {
            ThreeHourIntervalWeatherDTO response =
                    weatherClient.fetchForecastData(point.getLatitude(), point.getLongitude());

            ForecastAnalyser forecastAnalyser = new ForecastAnalyser();

            // Use analyser for core aggregation
            List<WeatherForecast> forecasts = parseApiResponse(response);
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
     * Parses the raw {@link ThreeHourIntervalWeatherDTO} from the API and transforms into list of {@link WeatherForecast} objects
     *
     * @param response the raw {@link ThreeHourIntervalWeatherDTO} object deserialized from the APIs JSON response
     * @return A sorted list of {@link WeatherForecast} objects for the next five days
     */
    private List<WeatherForecast> parseApiResponse(ThreeHourIntervalWeatherDTO response) {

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
                            ThreeHourIntervalWeatherDTO.Weather weatherData = data.weather.getFirst();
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
}
