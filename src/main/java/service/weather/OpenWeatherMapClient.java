package service.weather;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import service.weather.DTO.OneHourIntervalDTO;
import service.weather.DTO.ThreeHourIntervalDTO;

/**
 * Responsible for all communication with the OpenWeatherMap API.
 * This class handles the building of HTTP requests, sending them, and deserializing the JSON responses
 */
public class OpenWeatherMapClient {

    private static String API_KEY = System.getenv("API_KEY");
    private static final String FORECAST_API_URL =
            "https://api.openweathermap.org/data/2.5/forecast";
    private static final String HISTORY_API_URL =
            "https://history.openweathermap.org/data/2.5/history/city";

    private final HttpClient client;
    private final Gson gson;

    /**
     * Constructs a new OpenWeatherMapClient
     * Initialises HttpClient for making Api requests and the GSON lib for JSON parsing
     */
    public OpenWeatherMapClient() {
        this.client = HttpClient.newBuilder().build();
        this.gson = new Gson();
    }

    public static void setApiKey(String key) {
        API_KEY = key;
    }

    public static boolean hasApiKey() {
        return API_KEY != null && !API_KEY.isBlank();
    }

    public static String getApiKey() {
        return API_KEY;
    }

    /**
     * Executes an HTTP GET request to OpenWeatherMap API to fetch raw forecast data
     *
     * @param latitude the latitude of the request
     * @param longitude the longitude of the request
     * @return A {@link ThreeHourIntervalDTO}
     * @throws URISyntaxException       if the API url is malformed
     * @throws IOException              if an I/O error occurs during the request, or if server returns none 200 SC
     * @throws InterruptedException     if the API is not configured
     * @throws JsonSyntaxException      if the API response body cannot be parsed into ThreeHourIntervalDTO Object
     */
    public ThreeHourIntervalDTO fetchForecastData(double latitude, double longitude)
            throws URISyntaxException, IOException, InterruptedException {

        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            throw new IllegalStateException("Weather API Key not found.");
        }
        String url =
                String.format(
                        "%s?lat=%.6f&lon=%.6f&appid=%s&units=metric",
                        FORECAST_API_URL, latitude, longitude, API_KEY);

        HttpRequest request =
                (HttpRequest.newBuilder()
                        .uri(new URI(url))
                        .timeout(Duration.ofSeconds(10))
                        .GET()
                        .build());

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Unexpected response code: " + response.statusCode());
        }
        try {
            return gson.fromJson(response.body(), ThreeHourIntervalDTO.class);
        } catch (JsonSyntaxException e) {
            throw new JsonSyntaxException("Failed to parse weather API response", e);
        }
    }

    /**
     * Executes an HTTP GET request to OpenWeatherMap Historical API to fetch raw historical data
     *
     * @param latitude the latitude of the request
     * @param longitude the longitude of the request
     * @return A {@link OneHourIntervalDTO}
     * @throws URISyntaxException       if the API url is malformed
     * @throws IOException              if an I/O error occurs during the request, or if server returns none 200 SC
     * @throws InterruptedException     if the API is not configured
     * @throws JsonSyntaxException      if the API response body cannot be parsed into OneHourIntervalDTO Object
     */
    public OneHourIntervalDTO fetchHistoryData(
            double latitude, double longitude, Instant startUtc, int count)
            throws URISyntaxException, IOException, InterruptedException {

        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            throw new IllegalStateException("Weather API Key not found.");
        }

        String url =
                String.format(
                        "%s?lat=%.6f&lon=%.6f&type=hour&start=%d&cnt=%d&units=metric&appid=%s",
                        HISTORY_API_URL,
                        latitude,
                        longitude,
                        startUtc.truncatedTo(ChronoUnit.HOURS).getEpochSecond(),
                        168,
                        API_KEY);

        HttpRequest request =
                (HttpRequest.newBuilder()
                        .uri(new URI(url))
                        .timeout(Duration.ofSeconds(10))
                        .GET()
                        .build());

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Unexpected response code: " + response.statusCode());
        }
        try {
            return gson.fromJson(response.body(), OneHourIntervalDTO.class);
        } catch (JsonSyntaxException e) {
            throw new JsonSyntaxException("Failed to parse weather API response", e);
        }
    }
}
