package weather;

import data.Point;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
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

    private static final String API_KEY = System.getenv("API_KEY");
    private static final String API_URL = "https://api.openweathermap.org/data/2.5/forecast";

    private final HttpClient client;
    private final Gson gson;

    /**
     * Constructs a new WeatherService
     * Initialises HttpClient for making Api requests and the GSON lib for JSON parsing
     */
    public WeatherService() {
        this.client = HttpClient.newBuilder().build();
        this.gson = new Gson();

        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            logger.warn("Weather API Key not found.");
        }
    }

    /**
     * Gets the five-day weather forecast for a location
     *
     * @param point the point to get weather data for
     * @return A list of {@link WeatherForecast} objects, one per day. If Api call fails, falls back to default forecast
     */
    public List<WeatherForecast> getFiveDayForecast(Point point) {
        try {
            WeatherDTO response = makeApiCall(point.getLatitude(), point.getLongitude());
            return parseApiResponse(response);
        } catch (Exception e) {
            logger.error("Failed to fetch or parse weather data for location = {}", point, e);
            return getDefaultForecast();
        }
    }

    /**
     * Executes an HTTP GET request to OpenWeatherMap API to fetch raw forecast data
     * @param longitude the longitude of the request
     * @param latitude the latitude of the request
     * @return A {@link WeatherDTO}
     * @throws URISyntaxException       if the API url is malformed
     * @throws IOException              if an I/O error occurs during the request, or if server returns none 200 SC
     * @throws InterruptedException     if the API is not configured
     * @throws JsonSyntaxException      if the API response body cannot be parsed into WeatherDTO Object
     */

    WeatherDTO makeApiCall(double longitude, double latitude) throws URISyntaxException, IOException, InterruptedException {

        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            throw new IllegalStateException("Weather API Key not found.");
        }
        String url = String.format("%s?lat=%.6f&lon=%.6f&appid=%s&units=metric",
                API_URL, latitude, longitude, API_KEY);

        HttpRequest request = (HttpRequest.newBuilder().uri(new URI(url)).timeout(Duration.ofSeconds(10)).GET().build());
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Unexpected response code: " + response.statusCode());
        }
        try {
            return gson.fromJson(response.body(), WeatherDTO.class);
        } catch (JsonSyntaxException e) {
            throw new JsonSyntaxException("Failed to parse weather API response", e);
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
            return getDefaultForecast();
        }

        Map<LocalDate, WeatherDTO.WeatherData> dailyForecasts = response.list.stream().collect(
                Collectors.toMap(
                        data -> Instant.ofEpochSecond(data.dt)
                                .atZone(ZoneId.of("Pacific/Auckland"))
                                .toLocalDate(),
                        data -> data,
                        (existing, replacement) -> {
                            ZonedDateTime existingTime = Instant.ofEpochSecond(existing.dt).atZone(ZoneId.of("Pacific/Auckland"));
                            ZonedDateTime replacementTime = Instant.ofEpochSecond(replacement.dt).atZone(ZoneId.of("Pacific/Auckland"));
                            int existingHrDiff = Math.abs(existingTime.getHour() - 12);
                            int replacementHrDiff = Math.abs(replacementTime.getHour() - 12);

                            return replacementHrDiff < existingHrDiff ? replacement : existing;
                        }
                ));

        return dailyForecasts.entrySet().stream().sorted(Map.Entry.comparingByKey()).limit(5)
                .map(entry -> {
                    WeatherDTO.WeatherData data = entry.getValue();
                    WeatherDTO.Weather weatherInfo = data.weather.get(0);

                    double rainAmount = (data.rain != null) ? data.rain.threeHour : 0.0;
                    double snowAmount = (data.snow != null)  ? data.snow.threeHour : 0.0;

                    System.out.println("DEBUG: Mapping data for date: " + entry.getKey());
                    System.out.println("DEBUG: Raw temp value from DTO: " + data.main.temp);

                    return new WeatherForecast(
                            entry.getKey(),
                            data.main.temp,
                            data.main.tempMin,
                            data.main.tempMax,
                            data.main.feelsLike,
                            (double) data.main.humidity,
                            data.main.pressure,
                            data.wind.speed * 3.6,
                            data.wind.deg,
                            weatherInfo.description,
                            weatherInfo.icon,
                            data.pop * 100,
                            rainAmount,
                            snowAmount,
                            data.clouds.all,
                            data.visibility
                    );
                })
                .collect(Collectors.toList());
    }


    /**
     * Generates a default forecast - only used when API is unreachable or returns an error
     * @return A list of 5 {@link WeatherForecast} objects with placeholder data
     */
    private List<WeatherForecast> getDefaultForecast() {
            List<WeatherForecast> defaultForecast = new ArrayList<>();

            LocalDate today = LocalDate.now(ZoneId.of("Pacific/Auckland"));
            for (int i = 0; i < 5; i++) {
                defaultForecast.add(new WeatherForecast(
                        today.plusDays(i),
                        0.0, 0.0, 0.0, 0.0, 0.0,
                        0, 0.0, 0, "Weather Forecast Unavailable", "na",
                        0.0, 0.0, 0.0, 0, 0
                ));
            }
            return defaultForecast;
        }
}
