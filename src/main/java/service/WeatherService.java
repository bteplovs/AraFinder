package service;

import data.Point;
import weather.OpenWeatherMapClient;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.Gson;
import weather.WeatherDTO;
import weather.WeatherForecast;

import java.net.http.HttpClient;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class responsible for fetching five day / 3-hour weather forecast from OpenWeatherMap API.
 * Handles construction of API requests, parsing of JSON responses, and transformation of data into a user-usable format
 * Current a fallback mechanism to a default forecast - might need to change this to another system for offline use but fine for now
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
     * Gets the five-day weather forecast for a location
     *
     * @param point the point to get weather data for
     * @return A list of {@link WeatherForecast} objects, one per day. If Api call fails, falls back to default forecast
     */
    public List<WeatherForecast> getFiveDayThreeHourForecast(Point point) {
        try {
            WeatherDTO response = weatherClient.fetchForecastData(point.getLatitude(), point.getLongitude());
            return parseApiResponse(response);
        } catch (Exception e) {
            logger.error("Failed to fetch or parse weather data for location = {}", point, e);
            return Collections.emptyList();
        }
    }


    /**
     * Parses the raw {@link WeatherDTO} from the API and transforms into list of {@link WeatherForecast} objects
     * <p>
     * The OpenWeatherMap 5-day Forecast API returns data in 3-hour intervals. This method processes this data
     * by grouping data and selecting the entry closest to midday as the representative forecast for that day.
     * It maps the relevant fields to a new {@link WeatherForecast} object.
     * </p>
     * @param response the raw {@link WeatherDTO} object deserialized from the APIs JSON response
     * @return A sorted list of {@link WeatherForecast} objects for the next five days
     */

    private List<WeatherForecast> parseApiResponse(WeatherDTO response) {

        if (response == null || response.list == null || response.list.isEmpty()) {
            logger.warn("Empty or invalid API response received");
            return Collections.emptyList();
        }

        return response.list.stream()
                .map(data -> {
                    WeatherDTO.Weather weatherData = data.weather.get(0);
                    double rainAmount = (data.rain != null) ? data.rain.threeHour : 0.0;
                    double snowAmount = (data.snow != null) ? data.snow.threeHour : 0.0;

                    ZoneId nzZone = ZoneId.of("Pacific/Auckland");

                    return new WeatherForecast(
                            Instant.ofEpochSecond(data.dt).atZone(nzZone).toLocalDate(),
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
                            data.visibility
                    );
                })
                .collect(Collectors.toList());
    }
}
