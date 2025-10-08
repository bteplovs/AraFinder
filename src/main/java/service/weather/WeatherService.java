package service.weather;

import ai.onnxruntime.OrtException;
import data.model.Point;
import java.time.*;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.weather.DTO.OneHourIntervalDTO;
import service.weather.DTO.ThreeHourIntervalDTO;
import service.weather.alpinemodel.AlpineModelService;
import service.weather.alpinemodel.features.ModelForecastMapper;

import static service.weather.OpenWeatherMapDTOMapper.*;
import static service.weather.alpinemodel.features.ModelForecastMapper.toForecast;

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

            OneHourIntervalDTO response =
                    weatherClient.fetchHistoryData(
                            point.getLatitude(), point.getLongitude());

            List<WeatherForecast> hourly = parseHourlyApiResponse(response);
            assertContiguousSteps(hourly);

            return hourly;
        } catch (Exception e) {
            logger.error("Failed to fetch or parse weather data for location = {}", point, e);
            return Collections.emptyList();
        }
    }


    /**
     * Runs the model for a given point
     * @param point the point
     * @param clock the time
     * @return the predictions
     * @throws OrtException if the model has issues at runtime
     */
    public List<WeatherForecast> getAlpineForecast(Point point, Clock clock) throws OrtException {
        var hourly = getPastWeekHourlySteps(point, clock);
         float[] out = alpineModelService.predict(
                hourly, point.getLatitude(), point.getLongitude(), point.getElevation());
         return toForecast(out, clock);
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
