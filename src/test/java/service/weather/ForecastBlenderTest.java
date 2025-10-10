package service.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.time.*;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ForecastBlenderTest {

    private static final ZoneId NZ = ZoneId.of("Pacific/Auckland");
    private ForecastBlender forecastBlender;
    @InjectMocks private ForecastBlender underTest;

    @BeforeEach
    void setUp() {
        forecastBlender = new ForecastBlender();
    }

    @Test
    void mergeBothNullOrEmptyReturnsEmpty() {
        assertThat(forecastBlender.merge(null, null).isEmpty());
        assertThat(forecastBlender.merge(Collections.emptyList(), Collections.emptyList()));
    }

    @Test
    void mergeOnlyModelReturnsModel() {
        var t0 = nz(2025, 10, 10, 0);
        var model =
                List.of(
                        weatherForecast(
                                t0,
                                10.0,
                                10.0,
                                10.0,
                                50,
                                "cool",
                                "coolIcon",
                                100,
                                6969,
                                2000,
                                323));

        var out = forecastBlender.merge(Collections.emptyList(), model);
        assertThat(out).hasSize(1);
        assertThat(out.getFirst().getTemp()).isEqualTo(10.0);
        assertThat(out.getFirst().getCondition()).isEqualTo("cool");
    }

    @Test
    void mergeOnlyOwmReturnsOwm() {
        var t0 = nz(2025, 10, 10, 0);
        var owm =
                List.of(
                        weatherForecast(
                                t0,
                                10.0,
                                10.0,
                                10.0,
                                50,
                                "cool",
                                "coolIcon",
                                100,
                                1012,
                                20000,
                                10));

        var out = forecastBlender.merge(owm, Collections.emptyList());
        assertThat(out).hasSize(1);
        assertThat(out.getFirst().getTemp()).isEqualTo(10.0);
        assertThat(out.getFirst().getCondition()).isEqualTo("cool");
        assertThat(out.getFirst().getPressure()).isEqualTo(1012);
    }

    @Test
    void blendOwmAndModelHasRespectiveFields() {
        var t0 = nz(2025, 10, 10, 0);
        var model =
                List.of(
                        weatherForecast(
                                t0,
                                10.0,
                                10.0,
                                10.0,
                                50,
                                "cool",
                                "coolIcon",
                                100,
                                6060,
                                42000,
                                100));
        var owm =
                List.of(
                        weatherForecast(
                                t0,
                                50.0,
                                12.0,
                                10.0,
                                50,
                                "notAsCool",
                                "notAsCoolIcon",
                                100,
                                1012,
                                20000,
                                10));

        var out = forecastBlender.merge(owm, model);
        // successfully blends
        assertThat(out).hasSize(1);
        assertThat(out.getFirst().getTemp()).isEqualTo(10.0);
        assertThat(out.getFirst().getWindSpeed()).isEqualTo(10.0);
        // owm fields
        assertThat(out.getFirst().getCondition()).isEqualTo("notAsCool");
        assertThat(out.getFirst().getCondition()).isEqualTo("notAsCool");
        assertThat(out.getFirst().getIcon()).isEqualTo("notAsCoolIcon");
        assertThat(out.getFirst().getPressure()).isEqualTo(1012);
    }

    /* -- Helpers -- */

    private WeatherForecast weatherForecast(
            LocalDateTime dt,
            Double temp,
            Double windKmh,
            Double precipMm,
            Integer precipChancePct,
            // OWM-supplemental fields:
            String condition,
            String icon,
            Integer humidity,
            Integer pressure,
            Integer visibility,
            Integer cloud) {
        return new WeatherForecast.Builder()
                .dateTime(dt)
                .date(dt.toLocalDate())
                .temp(temp)
                .tempMin(temp)
                .tempMax(temp)
                .feelsLike(temp)
                .windDirection(180)
                .windSpeed(windKmh)
                .precipitationAmount(precipMm)
                .snowAmount(0.0)
                .precipitationChance(precipChancePct)
                .condition(condition)
                .icon(icon)
                .humidity(humidity)
                .pressure(pressure)
                .visibility(visibility)
                .cloudCover(cloud)
                .build();
    }

    private LocalDateTime nz(int year, int month, int day, int hour) {
        return LocalDateTime.of(year, month, day, hour, 0);
    }

    @Nested
    class WhenMerging {
        @BeforeEach
        void setup() {}
    }
}
