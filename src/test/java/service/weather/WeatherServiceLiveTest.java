// spotless:off
package service.weather;

import static org.assertj.core.api.Assertions.assertThat;

import data.model.Point;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("live")
class WeatherServiceLiveTest {

    @Test
    void callsOpenWeatherAndMapsReasonablyForecast() {
        // Skip if no key set
        String key = System.getenv("API_KEY");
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

    @Test
    void callsOpenWeatherAndMapsReasonablyHistorical() {
        String key = System.getenv("OPENWEATHER_API_KEY");
        if (key == null || key.isBlank()) {
            key = System.getenv("API_KEY");
        }

        WeatherService service = new WeatherService(new OpenWeatherMapClient());

        Point chch = new Point(172.6363, -43.5321);

        List<WeatherForecast> hours = service.getPastWeekHourlySteps(chch, java.time.Clock.systemUTC());

        assertThat(hours).isNotEmpty();
        assertThat(hours.size()).as("must be exactly 168 hourly steps").isEqualTo(168);

        hours.sort(Comparator.comparing(WeatherForecast::getDateTime));

        for (int i = 1; i < hours.size(); i++) {
            long dh = Duration.between(hours.get(i).getDate(), hours.get(i - 1).getDate()).toHours();
            assertThat(dh).as("gap at index " + i).isEqualTo(1L);
        }

        WeatherForecast hr0 = hours.getFirst();
        assertThat(hr0.getTemp()).isBetween(-30.0, 50.0);
        assertThat(hr0.getHumidity()).isBetween(0.0, 100.0);
        assertThat(hr0.getWindSpeed()).isGreaterThanOrEqualTo(0.0);


        System.out.printf("Fetched %d hourly records. First=%s, Last=%s%n",
                hours.size(), hours.getFirst().getDateTime(), hours.getLast().getDateTime());
        hours.stream().limit(5).forEach(w ->
                System.out.printf("%s  T=%.1f°C  RH=%.0f%%  P=%dhPa  wind=%.1f km/h%n",
                        w.getDateTime(), w.getTemp(), w.getHumidity(), w.getPressure(), w.getWindSpeed()));

    }
}
// spotless:on
