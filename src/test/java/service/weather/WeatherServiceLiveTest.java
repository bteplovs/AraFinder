// spotless:off
package service.weather;

import static org.assertj.core.api.Assertions.assertThat;

import data.model.Point;
import java.util.List;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("live")
class WeatherServiceLiveTest {

    @Test
    void callsOpenWeatherAndMapsReasonably() {
        // Skip if no key set
        String key = System.getenv("OPENWEATHER_API_KEY");
        if (key == null || key.isBlank()) {
            key = System.getenv("API_KEY");
        }
        Assumptions.assumeTrue(
                key != null && !key.isBlank(), "No OPENWEATHER_API_KEY; skipping live test");

        // Use the production constructor (reads env var)
        WeatherService svc = new WeatherService(new OpenWeatherMapClient());

        // Christchurch coordinates
        Point chch = new Point(172.6363, -43.5321);

        List<DailyWeatherSummary> forecasts = svc.getFiveDayThreeHourForecast(chch);

        // Basic shape
        assertThat(forecasts).isNotEmpty();
        assertThat(forecasts.size()).isBetween(40, 50);

        // Confirm we DID NOT hit the fallback path (getDefaultForecast())
        assertThat(forecasts.getFirst().getDominantIcon()).isNotEqualTo("na");
        assertThat(forecasts.getFirst().getDominantCondition())
                .isNotEqualTo("Weather Forecast Unavailable");

        // Ranges doesn't have to be exact at this point just not ridiculous
        var d0 = forecasts.getFirst();
        assertThat(d0.getMaxTemp()).isBetween(-30.0, 50.0);
        assertThat(d0.getAverageHumidity()).isBetween(0.0, 100.0);
        // assertThat(d0.getPrecipitationChance()).isBetween(0.0, 100.0); //TODO: add this into dws
        assertThat(d0.getAverageWindSpeed()).isGreaterThanOrEqualTo(0.0);

        // Dates should be non-decreasing
        for (int i = 1; i < forecasts.size(); i++) {
            assertThat(forecasts.get(i).getDate()).isAfterOrEqualTo(forecasts.get(i - 1).getDate());
        }

        System.out.printf("Successfully fetched %d forecast intervals.%n", forecasts.size());
        forecasts.forEach(
                f ->
                        System.out.printf(
                                "%s %s  low %.1f°C, high %.1f°C %s%n",
                                f.getDate(),
                                f.getDominantCondition(),
                                f.getMinTemp(),
                                f.getMaxTemp(),
                                f.getDominantCondition()));
    }
}
// spotless:on
