package service.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import service.weather.DTO.OneHourIntervalDTO;
import service.weather.DTO.ThreeHourIntervalDTO;

/**
 * Live integration tests for {@link OpenWeatherMapClient} requesting methods.
 * These tests hit the real OpenWeatherMap API and assert a basic shape and realistic variable ranges
 * There are separate tests for asserting that the data goes to the correct fields
 */
@Tag("live")
public class OpenWeatherMapClientTest {

    private final OpenWeatherMapClient client = new OpenWeatherMapClient();
    private static final double LAT = -43.5321; // Chch
    private static final double LON = 172.6363;

    @Test
    void fetchForecastData_returnsValidResponse()
            throws IOException, URISyntaxException, InterruptedException {

        // Skip test if no API key available
        assumeTrue(
                System.getenv("API_KEY") != null && !System.getenv("API_KEY").isBlank(),
                "API_KEY must be set to run live tests");

        ThreeHourIntervalDTO response = client.fetchForecastData(LAT, LON);

        assertThat(response).isNotNull();
        assertThat(response.list).isNotNull().isNotEmpty();
        ThreeHourIntervalDTO.WeatherData first = response.list.get(0);
        assertThat(first.main).isNotNull();
        assertThat(first.main.temp).isBetween(-80.0, 80.0);
        assertThat(response.city).isNotNull();
    }

    @Test
    void fetchHistoryData_returnsValidResponse()
            throws IOException, URISyntaxException, InterruptedException {

        // Skip test if no API key available
        assumeTrue(
                System.getenv("API_KEY") != null && !System.getenv("API_KEY").isBlank(),
                "API_KEY must be set to run live tests");

        OneHourIntervalDTO response =
                client.fetchHistoryData(
                        LAT, LON, Instant.now().minus(Duration.ofHours(168)), Instant.now());

        assertThat(response).isNotNull();
        assertThat(response.list).isNotNull().isNotEmpty();
        OneHourIntervalDTO.HourlyInterval first = response.list.get(0);
        assertThat(first.main).isNotNull();
        assertThat(first.main.temp).isBetween(-80.0, 80.0);
        assertThat(response.list.size()).isEqualTo(168); // required size for alpine model
    }
}
