package weather;

import data.Point;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;
import service.WeatherService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("live")
class WeatherServiceLiveIT {

    @Test
    void callsOpenWeatherAndMapsReasonably() {
        // Skip if no key set
        String key = System.getenv("OPENWEATHER_API_KEY");
        if (key == null || key.isBlank()) {
            key = System.getenv("API_KEY");
        }
        Assumptions.assumeTrue(key != null && !key.isBlank(), "No OPENWEATHER_API_KEY; skipping live test");

        // Use the production constructor (reads env var)
        WeatherService svc = new WeatherService();

        // Christchurch coordinates
        Point chch = new Point(172.6363, -43.5321);

        List<WeatherForecast> forecasts = svc.getFiveDayForecast(chch);

        // Basic shape
        assertThat(forecasts).isNotEmpty();
        assertThat(forecasts.size()).isBetween(1, 5);

        // Confirm we DID NOT hit the fallback path (getDefaultForecast())
        assertThat(forecasts.get(0).getIcon()).isNotEqualTo("na");
        assertThat(forecasts.get(0).getCondition()).isNotEqualTo("Weather Forecast Unavailable");

        // Ranges doesnt have to be exact at this point just not ridiculous
        var d0 = forecasts.get(0);
        assertThat(d0.getTemp()).isBetween(-30.0, 50.0);
        assertThat(d0.getHumidity()).isBetween(0.0, 100.0);
        assertThat(d0.getPrecipitationChance()).isBetween(0.0, 100.0);
        assertThat(d0.getWindSpeed()).isGreaterThanOrEqualTo(0.0);

        // Dates should be non-decreasing
        for (int i = 1; i < forecasts.size(); i++) {
            assertThat(forecasts.get(i).getDate())
                    .isAfterOrEqualTo(forecasts.get(i - 1).getDate());
        }

        System.out.printf("Got %d days%n", forecasts.size());
        forecasts.forEach(f -> System.out.printf("%s  %.1f°C  %s%n",
                f.getDate(), f.getTemp(), f.getCondition()));
    }
}
