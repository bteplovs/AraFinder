package service.weather;

import static service.weather.OpenWeatherMapParser.parseHourlyApiResponse;
import static service.weather.OpenWeatherMapParser.parseThreeHourApiResponse;

import ai.onnxruntime.OrtException;
import data.model.Point;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.weather.DTO.OneHourIntervalDTO;
import service.weather.DTO.ThreeHourIntervalDTO;
import service.weather.alpinemodel.AlpineModelService;
import service.weather.alpinemodel.features.ModelForecastMapper;

/**
 * Service class acts as a coordinator for fetching the data from {@link OpenWeatherMapClient} and processing it.
 * Uses a client to get raw data and then transforms it into a clean, usable format.
 */
public class WeatherService {

    private static final double ALPINE_THRESHOLD_M = 800.0;

    private static final Logger logger = LogManager.getLogger(WeatherService.class);
    private final OpenWeatherMapClient weatherClient;
    private final AlpineModelService alpineModelService;
    private final ForecastBlender forecastBlender = new ForecastBlender();

    /**
     * Constructs a WeatherService using the {@link AlpineModelService} createDefault() factory to load model and
     * scaler from the default paths
     * @param weatherClient The client used to fetch the data from OpenWeatherMap API
     */
    public WeatherService(OpenWeatherMapClient weatherClient) {
        this(weatherClient, AlpineModelService.createDefault());
    }

    /**
     * Constructor for testing
     * @param weatherClient an instance of OpenWeatherMapClient
     * @param alpineModelService an instance of AlpineModelService
     */
    public WeatherService(
            OpenWeatherMapClient weatherClient, AlpineModelService alpineModelService) {
        this.weatherClient = weatherClient;
        this.alpineModelService = alpineModelService;
    }

    /**
     * Runs the model for a given point
     * @param point the point
     * @param clock the time
     * @return the predictions
     * @throws OrtException if the model has issues at runtime
     */
    public List<DailyWeatherSummary> getAlpineForecast(Point point, Clock clock)
            throws OrtException {

        final int NUM_INPUT_STEPS = 168;
        final int NUM_OUTPUT_STEPS = 48;
        final int NUM_FEATURES = 8;

        if (point.getElevation() < ALPINE_THRESHOLD_M) {
            return getFiveDayThreeHourForecast(
                    point); // fall back to OWM if call site is not considered alpine
        }
        try {
            var hourly = getPastWeekHourlySteps(point, clock);
            if (hourly.size() != NUM_INPUT_STEPS) {
                logger.warn("Expected 168 hourly steps, got {}", hourly.size());
                return getFiveDayThreeHourForecast(point);
            }
            float[] out =
                    alpineModelService.predict(
                            hourly,
                            point.getLatitude(),
                            point.getLongitude(),
                            point.getElevation());

            if (out == null || out.length != NUM_OUTPUT_STEPS * NUM_FEATURES) {
                logger.warn("Expected model output size: {}", out == null ? 0 : out.length);
                return getFiveDayThreeHourForecast(point);
            }

            Instant baseUtc =
                    hourly.get(hourly.size() - 1)
                            .getDateTime()
                            .atOffset(ZoneOffset.UTC)
                            .toInstant();
            List<WeatherForecast> next48 =
                    ModelForecastMapper.toForecast(out, baseUtc, alpineModelService.standardizer());

            ThreeHourIntervalDTO response =
                    weatherClient.fetchForecastData(point.getLatitude(), point.getLongitude());
            List<WeatherForecast> owmForecast = parseThreeHourApiResponse(response);

            List<WeatherForecast> merged = forecastBlender.merge(owmForecast, next48);

            Instant lastModelT =
                    next48.get(next48.size() - 1)
                            .getDateTime()
                            .atOffset(ZoneOffset.UTC)
                            .toInstant();
            owmForecast.stream()
                    .filter(
                            f ->
                                    f.getDateTime()
                                            .atOffset(ZoneOffset.UTC)
                                            .toInstant()
                                            .isAfter(lastModelT))
                    .sorted(
                            Comparator.comparing(
                                    f -> f.getDateTime().atOffset(ZoneOffset.UTC).toInstant()))
                    .forEach(merged::add);

            merged.sort(
                    Comparator.comparing(
                            f -> f.getDateTime().atOffset(ZoneOffset.UTC).toInstant()));

            Instant nowUtc = Instant.now(clock).truncatedTo(ChronoUnit.HOURS);
            Instant cutoffUtc = nowUtc.plus(5, ChronoUnit.DAYS);

            merged =
                    merged.stream()
                            .filter(
                                    f ->
                                            f.getDateTime()
                                                    .atOffset(ZoneOffset.UTC)
                                                    .toInstant()
                                                    .isBefore(cutoffUtc))
                            .sorted(
                                    Comparator.comparing(
                                            f ->
                                                    f.getDateTime()
                                                            .atOffset(ZoneOffset.UTC)
                                                            .toInstant()))
                            .toList();

            LocalDateTime sunrise = toNZDateTime(response.city.sunrise);
            LocalDateTime sunset = toNZDateTime(response.city.sunset);

            List<DailyWeatherSummary> summary = new ForecastAnalyser().summaryDaily(merged);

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
            logger.warn("Alpine model path failed, falling back to OWM", e);
            return getFiveDayThreeHourForecast(point);
        }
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
            logger.warn("Failed to fetch or parse weather data for location = {}", point, e);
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

            Instant endUtc = ZonedDateTime.now(clock).truncatedTo(ChronoUnit.HOURS).toInstant();
            Instant startUtc = endUtc.minus(Duration.ofHours(168));

            OneHourIntervalDTO response =
                    weatherClient.fetchHistoryData(
                            point.getLatitude(), point.getLongitude(), startUtc, 168);

            List<WeatherForecast> hourly = parseHourlyApiResponse(response);
            ZoneId NZ = ZoneId.of("Pacific/Auckland");

            LocalDateTime startHour = LocalDateTime.ofInstant(startUtc, NZ);
            LocalDateTime endHourExclusive = LocalDateTime.ofInstant(endUtc, NZ);

            return hourly;
        } catch (Exception e) {
            logger.warn("Failed to fetch or parse weather data for location = {}", point, e);
            return Collections.emptyList();
        }
    }

    /* -- Helpers -- */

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
        ZoneId NZ = ZoneId.of("Pacific/Auckland");

        for (int i = 1; i < list.size(); i++) {
            long hr =
                    Duration.between(
                                    list.get(i - 1).getDateTime().atZone(NZ).toInstant(),
                                    list.get(i).getDateTime().atZone(NZ).toInstant())
                            .toHours();
            if (hr != 1) {
                throw new IllegalStateException("Gap at " + list.get(i - 1).getDateTime());
            }
        }
    }
}
