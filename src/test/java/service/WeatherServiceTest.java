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

    /**
     * Provides a complete, sample JSON response mimicking the OpenWeatherMap API.
     * Includes all the new fields needed for comprehensive testing.
     *
     * @return A string containing a valid JSON response.
     */
    public static String validJSONResponse() {
        // language=json
        return """
                {
                  "cod": "200",
                  "list": [
                    {
                      "dt": 1757721600,
                      "dt_txt": "2025-09-13 12:00:00",
                      "main": { "temp": 4.2, "feels_like": 1.1, "temp_min": 3.9, "temp_max": 5.0, "pressure": 1020, "humidity": 93 },
                      "weather": [{ "description": "light snow", "icon": "13d" }],
                      "clouds": { "all": 100 },
                      "wind": { "speed": 2.5, "deg": 330, "gust": 4.1 },
                      "visibility": 3000,
                      "pop": 0.95,
                      "rain": null,
                      "snow": { "3h": 0.5 }
                    },
                    {
                      "dt": 1757808000,
                      "dt_txt": "2025-09-14 12:00:00",
                      "main": { "temp": 8.5, "feels_like": 7.2, "temp_min": 7.0, "temp_max": 9.0, "pressure": 1018, "humidity": 85 },
                      "weather": [{ "description": "scattered clouds", "icon": "03d" }],
                      "clouds": { "all": 40 },
                      "wind": { "speed": 3.1, "deg": 280, "gust": 5.0 },
                      "visibility": 10000,
                      "pop": 0.1,
                      "rain": null,
                      "snow": null
                    },
                    {
                      "dt": 1757894400,
                      "dt_txt": "2025-09-15 12:00:00",
                      "main": { "temp": 12.0, "feels_like": 11.5, "temp_min": 10.0, "temp_max": 13.0, "pressure": 1015, "humidity": 70 },
                      "weather": [{ "description": "clear sky", "icon": "01d" }],
                      "clouds": { "all": 0 },
                      "wind": { "speed": 1.5, "deg": 190, "gust": 2.5 },
                      "visibility": 10000,
                      "pop": 0.0,
                      "rain": null,
                      "snow": null
                    },
                    {
                      "dt": 1757980800,
                      "dt_txt": "2025-09-16 12:00:00",
                      "main": { "temp": 10.1, "feels_like": 9.0, "temp_min": 9.5, "temp_max": 11.0, "pressure": 1016, "humidity": 75 },
                      "weather": [{ "description": "broken clouds", "icon": "04d" }],
                      "clouds": { "all": 75 },
                      "wind": { "speed": 4.0, "deg": 210, "gust": 6.0 },
                      "visibility": 9000,
                      "pop": 0.2,
                      "rain": null,
                      "snow": null
                    },
                    {
                      "dt": 1758067200,
                      "dt_txt": "2025-09-17 12:00:00",
                      "main": { "temp": 7.8, "feels_like": 6.0, "temp_min": 7.0, "temp_max": 8.5, "pressure": 1019, "humidity": 80 },
                      "weather": [{ "description": "light rain", "icon": "10d" }],
                      "clouds": { "all": 90 },
                      "wind": { "speed": 3.2, "deg": 160, "gust": 5.5 },
                      "visibility": 8000,
                      "pop": 0.6,
                      "rain": { "3h": 0.8 },
                      "snow": null
                    }
                  ]
                }
        """;
    }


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
        WeatherDTO mockWeatherDTO = gson.fromJson(validJSONResponse(), WeatherDTO.class);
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
        // language=json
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
        // language=json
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


