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
     * @return A list of {@link WeatherForecast} objects, one per day. If Api call fails, falls back to empty list
     */
    public List<WeatherForecast> getFiveDayThreeHourForecast(Point point) {
        try {
            WeatherDTO response =
                    weatherClient.fetchForecastData(point.getLatitude(), point.getLongitude());
            return parseApiResponse(response);
        } catch (Exception e) {
            logger.error("Failed to fetch or parse weather data for location = {}", point, e);
            return Collections.emptyList();
        }
    }

    /**
     * Parses the raw {@link WeatherDTO} from the API and transforms into list of {@link WeatherForecast} objects
     *
     * @param response the raw {@link WeatherDTO} object deserialized from the APIs JSON response
     * @return A sorted list of {@link WeatherForecast} objects for the next five days
     */
    private List<WeatherForecast> parseApiResponse(WeatherDTO response) {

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
                            WeatherDTO.Weather weatherData = data.weather.getFirst();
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
}
