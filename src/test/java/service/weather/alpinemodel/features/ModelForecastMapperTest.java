package service.weather.alpinemodel.features;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.within;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.Test;
import service.weather.WeatherForecast;
import service.weather.alpinemodel.AlpineModelService;

class ModelForecastMapperTest {

    private static final int STEPS = 48;
    private static final int FEATURES = 8;
    private static final ZoneId NZ = ZoneId.of("Pacific/Auckland");

    @Test
    void throwsOnWrongLength() {

        float[] bad = new float[STEPS * FEATURES - 7];
        Clock clock = Clock.fixed(Instant.now(), NZ);

        assertThatThrownBy(
                        () ->
                                ModelForecastMapper.toForecast(
                                        bad,
                                        clock,
                                        AlpineModelService.createDefault().standardizer()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("flat.length != STEPS * FEATURES");
    }

    @Test
    void produces48SequentialHrsFromClockStart() {
        Clock clock = fixedClockHour("2025-10-08T00:00:00Z");
        float[] flat = zeros();

        List<WeatherForecast> out =
                ModelForecastMapper.toForecast(
                        flat, clock, AlpineModelService.createDefault().standardizer());
        assertThat(out).hasSize(48);
        LocalDateTime start = LocalDateTime.now(clock).truncatedTo(ChronoUnit.HOURS);
        for (int i = 0; i < 48; i++) {
            assertThat(out.get(i).getDateTime()).isEqualTo(start.plusHours(i));
        }
    }

    @Test
    void windDirectionAndSpeedAreMapped() {

        int step = 5;
        FeatureStandardizer scaler = AlpineModelService.createDefault().standardizer();

        float uZ = (float) ((0.0 - scaler.meanOf("wind_u")) / scaler.stdOf("wind_u"));
        float vZ = (float) ((-10.0 - scaler.meanOf("wind_v")) / scaler.stdOf("wind_v"));

        float[] flat = baseWith(step, 0f, uZ, vZ, 10f, -10f, 0f, -10f, -0f);
        Clock clock = fixedClockHour("2025-10-08T00:00:00Z");

        List<WeatherForecast> out = ModelForecastMapper.toForecast(flat, clock, scaler);
        WeatherForecast weatherForecast = out.get(step);

        assertThat(weatherForecast.getWindDirection()).isEqualTo(360);
        assertThat(weatherForecast.getWindSpeed()).isCloseTo(36.0, within(1.0));
    }

    @Test
    void tempAndDerivedFieldsAreMapped() {
        int step = 10;
        FeatureStandardizer scaler = AlpineModelService.createDefault().standardizer();
        float tempZ = (float) ((2.5 - scaler.meanOf("temp")) / scaler.stdOf("temp"));

        float[] flat = baseWith(step, tempZ, 0f, -1f, 0f, -10f, 0f, -10f, 0f);
        Clock clock = fixedClockHour("2025-10-08T00:00:00Z");

        WeatherForecast weatherForecast =
                ModelForecastMapper.toForecast(flat, clock, scaler).get(step);

        assertThat(weatherForecast.getTemp()).isCloseTo(2.5, within(1e-6));
        assertThat(weatherForecast.getTempMin()).isCloseTo(2.5, within(1e-6));
        assertThat(weatherForecast.getTempMax()).isCloseTo(2.5, within(1e-6));
        assertThat(weatherForecast.getFeelsLike()).isCloseTo(2.5, within(1e-6));

        assertThat(weatherForecast.getHumidity()).isNaN();
        assertThat(weatherForecast.getPressure()).isEqualTo(-1);
        assertThat(weatherForecast.getCloudCover()).isEqualTo(0);
        assertThat(weatherForecast.getVisibility()).isEqualTo(10000);
    }

    /* -- Helpers --*/
    private float[] zeros() {
        return new float[STEPS * FEATURES];
    }

    /* -- Builds a float[] with safe defaults to avoid hand writing all numbers -- */
    private float[] baseWith(
            int step,
            float temp,
            float u,
            float v,
            float windMs,
            float rainLogit,
            float rainMm,
            float snowLogit,
            float snowMm) {
        float[] flat = zeros();
        for (int i = 0; i < STEPS; i++) {
            int j = i * FEATURES;
            flat[j + 0] = 0f; // temp
            flat[j + 1] = 0f; // u
            flat[j + 2] = 0f; // v
            flat[j + 3] = 0f; // wind speed ms
            flat[j + 4] = -10f; // rain prob logit -> ~0
            flat[j + 5] = 0f; // rain mm
            flat[j + 6] = -10f; // snow prob logit -> ~0
            flat[j + 7] = 0f; // snow mm
        }
        int k = step * FEATURES;
        flat[k + 0] = temp;
        flat[k + 1] = u;
        flat[k + 2] = v;
        flat[k + 3] = windMs;
        flat[k + 4] = rainLogit;
        flat[k + 5] = rainMm;
        flat[k + 6] = snowLogit;
        flat[k + 7] = snowMm;
        return flat;
    }

    private Clock fixedClockHour(String utcIsoHour) {
        // utcIsoHour must be on the hour, e.g. "2025-10-08T00:00:00Z"
        Instant instant = Instant.parse(utcIsoHour);
        return Clock.fixed(instant, NZ);
    }

    private FeatureStandardizer sc() {
        return AlpineModelService.createDefault().standardizer();
    }

    private float z(String col, double v) {
        var s = sc();
        return (float) ((v - s.meanOf(col)) / s.stdOf(col));
    }
}
