package service.weather;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import data.model.Point;
import java.time.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import service.weather.DTO.OneHourIntervalDTO;
import service.weather.DTO.ThreeHourIntervalDTO;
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
        verify(client, atLeastOnce()).fetchForecastData(anyDouble(), anyDouble());

        model.close();
    }

    @Test
    void endToEndAlpineModelPipeline() throws Exception {
        OpenWeatherMapClient mockClient = mock(OpenWeatherMapClient.class);
        AlpineModelService mockModel = mock(AlpineModelService.class);

        float[] fakeOut = new float[48 * 8];
        when(mockModel.predict(anyList(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(fakeOut);

        ThreeHourIntervalDTO dto = new ThreeHourIntervalDTO();
        dto.city = new ThreeHourIntervalDTO.City();
        dto.city.sunrise = 1728478300L;
        dto.city.sunset = 1728530500L;
        dto.list = Collections.emptyList();

        when(mockClient.fetchForecastData(anyDouble(), anyDouble())).thenReturn(dto);

        WeatherService service = new WeatherService(mockClient, mockModel);

        var result = service.getAlpineForecast(new Point(-43.595, 170.142, 900), Clock.systemUTC());

        assertNotNull(result);
        verify(mockClient, atLeastOnce()).fetchForecastData(anyDouble(), anyDouble());
    }
}
