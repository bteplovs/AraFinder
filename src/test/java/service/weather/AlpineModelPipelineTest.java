package service.weather;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import data.model.Point;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import service.weather.DTO.OneHourIntervalDTO;
import service.weather.alpinemodel.AlpineModelService;
import service.weather.alpinemodel.features.FeatureStandardizer;
import service.weather.alpinemodel.onnx.OnnxRunner;

@Tag("Live")
public class AlpineModelPipelineTest {

    private static final double ELEVATION = 1200.0;

    @Test
    void alpineModelPipeline() throws Exception {

        var runner = OnnxRunner.fromResource("artifacts/alpine_weather.onnx");
        var scaler = FeatureStandardizer.loadFromClassPath("artifacts/scaler.json");
        var model = new AlpineModelService(runner, scaler);

        // mock history api
        var client = mock(OpenWeatherMapClient.class);
        var start = LocalDateTime.of(2025, 8, 1, 0, 0);
        var hourly = TestUtils.hourly(start, 168);
        OneHourIntervalDTO response = TestUtils.toHistoryDto(hourly);
        when(client.fetchHistoryData(anyDouble(), anyDouble(), any(Instant.class), eq(168)))
                .thenReturn(response);

        // weather service using real model
        var service = new WeatherService(client, model);
        var clock =
                Clock.fixed(
                        start.atZone(ZoneId.of("Pacific/Auckland")).toInstant(), ZoneId.of("UTC"));
        var point = new Point(170.142, -43.595, ELEVATION);

        // run end to end
        List<DailyWeatherSummary> out = service.getAlpineForecast(point, clock);

        assertNotNull(out);
        out.forEach(
                day -> {
                    assertNotNull(day);
                    assertNotNull(day.getIntervals());
                    assertTrue(Double.isFinite(day.getAverageWindSpeed()));
                    assertTrue(Double.isFinite(day.getAverageWindDirection()));
                    assertTrue(Double.isFinite(day.getTotalRain()));
                    assertTrue(Double.isFinite(day.getTotalSnow()));
                    assertTrue(Double.isFinite(day.getMinTemp()));
                    assertTrue(Double.isFinite(day.getMaxTemp()));
                });

        verify(client, times(1))
                .fetchHistoryData(anyDouble(), anyDouble(), any(Instant.class), eq(168));
        verify(client, never()).fetchForecastData(anyDouble(), anyDouble());

        model.close();
    }

    @Test
    void endToEndAlpineModelPipeline() throws Exception {

        String apiKey = System.getenv("API_KEY");
        Assumptions.assumeTrue(System.getenv("API_KEY") != null, "API_KEY not set");

        Point point = new Point(172.6366, -43.5320, 1200.0); // chch

        Clock clock =
                Clock.fixed(
                        ZonedDateTime.now(ZoneId.of("UTC"))
                                .truncatedTo(ChronoUnit.HOURS)
                                .toInstant(),
                        ZoneId.of("UTC"));

        OpenWeatherMapClient client = new OpenWeatherMapClient();
        WeatherService service = new WeatherService(client, AlpineModelService.createDefault());

        List<DailyWeatherSummary> days = service.getAlpineForecast(point, clock);

        assertNotNull(days);
        assertFalse(days.isEmpty());

        List<WeatherForecast> hours =
                days.stream()
                        .flatMap(d -> d.getIntervals().stream())
                        .sorted(Comparator.comparing(WeatherForecast::getDateTime))
                        .collect(Collectors.toList());

        assertEquals(48, hours.size());

        for (int i = 1; i < hours.size(); i++) {
            long timeDelta =
                    Duration.between(hours.get(i - 1).getDateTime(), hours.get(i).getDateTime())
                            .toHours();
            assertEquals(1, timeDelta);
        }
    }
}
