package service.elevation;


import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;


public class OpenTopoClient {

    private static final String OPEN_TOPO_API_KEY = System.getenv("OPEN_TOPO_API_KEY");
    private static final String API_URL = "https://api.opentopodata.org/v1/nzdem8m";

    private final HttpClient client;
    private final Gson gson;

    /**
     * Constructs a new OpenTopoClient
     * Initialises HttpClient for making Api requests and the GSON lib for JSON parsing
     */
    public OpenTopoClient() {
        this.client = HttpClient.newHttpClient();
        this.gson = new Gson();
    }

    /**
     * Executes an HTTP GET  request to Open Topo to fetch the elevation at a point
     * @param latitude the latitude of the request
     * @param longitude the longitude of the request
     * @return a {@link ElevationDTO}
     * @throws IOException                  if an I/O error occurs during the request, or if server returns none 200 SC
     * @throws URISyntaxException           if the API url is malformed
     * @throws InterruptedException         if the API is not configured
     * @throws JsonSyntaxException          if the API response body cannot be parsed into ThreeHourIntervalDTO Object
     */
    public ElevationDTO fetchElevation(double latitude, double longitude)
            throws IOException, URISyntaxException, InterruptedException {

        if (OPEN_TOPO_API_KEY == null || OPEN_TOPO_API_KEY.isEmpty()) {
            throw new IllegalStateException("OPEN_TOPO_API_KEY not found");
        }

        String url = String.format("%s?locations=%.6f,%.6f", API_URL, latitude, longitude);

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
            return gson.fromJson(response.body(), ElevationDTO.class);
        } catch (JsonSyntaxException e) {
            throw new JsonSyntaxException("Failed to parse Open Topo Response", e);
        }
    }
}
