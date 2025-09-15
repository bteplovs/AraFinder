package service;

import com.google.gson.Gson;

import data.Point;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import weather.OpenWeatherMapClient;
import weather.WeatherDTO;
import weather.WeatherForecast;

import java.io.IOException;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class WeatherServiceTest {

    private final Gson gson = new Gson();

    @Mock
    private OpenWeatherMapClient mockClient;

    private WeatherService weatherService;
    private Point testPoint;


    @BeforeEach
    void setUp() throws URISyntaxException, IOException, InterruptedException {
        weatherService = new WeatherService(mockClient);
        // Christchurch coords
        testPoint = new Point(-43.5321, 172.6363);
    }

    @Test
    @DisplayName("Should return a valid 5 day forecast on successful API call")
    void getFiveDayThreeHourForecast() throws Exception {
        // configure mock client to return a successful response
        WeatherDTO mockWeatherDTO = gson.fromJson(TestUtils.validJSONResponse(), WeatherDTO.class);
        when(mockClient.fetchForecastData(anyDouble(), anyDouble())).thenReturn(mockWeatherDTO);

        List<WeatherForecast> forecasts = weatherService.getFiveDayThreeHourForecast(testPoint);

        assertThat(forecasts).hasSize(5);


        WeatherForecast firstDay = forecasts.get(0);
        assertThat(firstDay.getDate()).isEqualTo(LocalDate.of(2025, 9, 13));
        assertThat(firstDay.getTemp()).isEqualTo(4.2);
        assertThat(firstDay.getFeelsLike()).isEqualTo(1.1);
        assertThat(firstDay.getTempMin()).isEqualTo(3.9);
        assertThat(firstDay.getTempMax()).isEqualTo(5.0);
        assertThat(firstDay.getPressure()).isEqualTo(1020);
        assertThat(firstDay.getCondition()).isEqualTo("light snow");
        assertThat(firstDay.getCloudCover()).isEqualTo(100);
        assertThat(firstDay.getPrecipitationAmount()).isEqualTo(0.0); // Rain was null
        assertThat(firstDay.getSnowAmount()).isEqualTo(0.5);

        WeatherForecast secondDay = forecasts.get(1);
        assertThat(secondDay.getDate()).isEqualTo(LocalDate.of(2025, 9, 14));
        assertThat(secondDay.getTemp()).isEqualTo(8.5);
        assertThat(secondDay.getCondition()).isEqualTo("scattered clouds");
        assertThat(secondDay.getCloudCover()).isEqualTo(40);
        assertThat(secondDay.getSnowAmount()).isEqualTo(0.0); // Snow was null
    }

    @Test
    @DisplayName("Converts wind speed from m/s to km/h and maps POP to percent")
    void convertsWindSpeedAndPop() throws Exception {
        String json = """
                {
                    "cod": "200",
                    "list": [
                    {
                    "dt": 1757721600, "dt_txt": "2025-09-13 12:00:00",
                    "main": { "temp": 10.0, "feels_like": 9.5, "temp_min": 9.0, "temp_max": 11.0, "pressure": 1012, "humidity": 70 },
                    "weather": [{ "description": "breeze", "icon": "02d" }],
                    "clouds": { "all": 20 },
                    "wind": { "speed": 2.0, "deg": 90, "gust": 3.0 },
                    "visibility": 10000, "pop": 0.75, "rain": null, "snow": null
                    }
                ]
                }
                """;
        WeatherDTO mockWeatherDTO = gson.fromJson(json, WeatherDTO.class);
        when(mockClient.fetchForecastData(anyDouble(), anyDouble())).thenReturn(mockWeatherDTO);

        List<WeatherForecast> forecasts = weatherService.getFiveDayThreeHourForecast(testPoint);

        assertThat(forecasts).hasSize(1);
        WeatherForecast firstDay = forecasts.get(0);

        assertThat(firstDay.getWindSpeed()).isEqualTo(7.2);
        assertThat(firstDay.getWindDirection()).isEqualTo(90);
        assertThat(firstDay.getPrecipitationChance()).isEqualTo(75.0);
        assertThat(firstDay.getCondition()).isEqualTo("breeze");

    }


    @Test
    void whenListIsNullReturnsEmptyList() throws Exception {

        List<WeatherForecast> forecasts = weatherService.getFiveDayThreeHourForecast(null);
        assertThat(forecasts).isEmpty();
    }

    @Test
    void skipMainObjectMissingEntries() throws Exception {
        String json = """
        {
            "cod": "200",
            "list": [
                { "dt": 1757721600, "main": null, "weather": [{"description":"a"}] },
                {
                    "dt": 1757808000,
                    "main": { "temp": 10.0, "feels_like": 9.5, "temp_min": 9.0, "temp_max": 11.0, "pressure": 1012, "humidity": 70 },
                    "weather": [{"description":"b", "icon":"01d"}],
                    "wind": { "speed": 1.0, "deg": 90 },
                    "clouds": { "all": 20 },
                    "pop": 0.1
                }
            ]
        }
        """;
        WeatherDTO mockDto = gson.fromJson(json, WeatherDTO.class);
        when(mockClient.fetchForecastData(anyDouble(), anyDouble())).thenReturn(mockDto);
        List<WeatherForecast> forecasts = weatherService.getFiveDayThreeHourForecast(testPoint);

        assertThat(forecasts).hasSize(1);
        assertThat(forecasts.get(0).getCondition()).isEqualTo("b");
    }
}
