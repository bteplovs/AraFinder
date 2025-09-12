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
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;


public class WeatherService {

    private static final Logger logger = LogManager.getLogger(WeatherService.class);

    private static final String API_KEY = System.getenv("API_KEY");
    private static final String API_URL = "https://api.openweathermap.org/data/2.5/forecast";

    private final HttpClient client;
    private final Gson gson;

    public WeatherService() {
        this.client = HttpClient.newBuilder().build();
        this.gson = new Gson();

        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            logger.warn("Weather API Key not found.");
        }
    }

    /**
     * Get the five-day weather forecast for a location
     *
     * @param point the point to get weather data for
     * @return CompletableFuture containing a list of weather forecasts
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

    private WeatherDTO makeApiCall(double longitude, double latitude) throws URISyntaxException, IOException, InterruptedException {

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
                    LocalDate date = entry.getKey();
                    WeatherDTO.WeatherData data = entry.getValue();
                    WeatherDTO.Weather weatherInfo = data.weather.get(0);

                    return new WeatherForecast(
                            date,
                            data.main.temp,
                            data.main.feelsLike,
                            data.main.humidity,
                            data.wind.speed * 3.6,
                            weatherInfo.description,
                            weatherInfo.icon,
                            data.pop * 100,
                            (data.rain != null) ? data.rain.threeHour : 0.0
                    );
                })
                .collect(Collectors.toList());
    }

    private List<WeatherForecast> getDefaultForecast() {
            List<WeatherForecast> defaultForecast = new ArrayList<>();

            LocalDate today = LocalDate.now(ZoneId.of("Pacific/Auckland"));
            for (int i = 0; i < 5; i++) {
                defaultForecast.add(new WeatherForecast(
                        today.plusDays(i),
                        0.0,
                        0.0,
                        0.0,
                        0.0,
                        "Weather Forecast Unavailable",
                        "Weather Forecast Unavailable",
                        0.0,
                        0.0
                ));
            }
            return defaultForecast;
        }

}
