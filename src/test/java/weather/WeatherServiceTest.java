package weather;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import data.Point;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class WeatherServiceTest {

    @Spy
    private Gson gson = new Gson();

    @Mock
    private HttpClient httpClient;

    @Mock
    private HttpResponse<String> httpResponse;

    @Spy
    @InjectMocks
    private WeatherService weatherService;
    private Point testPoint;


    @BeforeEach
    void setUp() throws URISyntaxException, IOException, InterruptedException {
        // CHCH coords
        testPoint = new Point(172.6363, -43.5321);

        WeatherDTO mockWeatherDTO = gson.fromJson(TestUtils.validJSONResponse(), WeatherDTO.class);
        doReturn(mockWeatherDTO).when(weatherService).makeApiCall(anyDouble(), anyDouble());
    }

    @Test
    @DisplayName("Should return a valid 5 day forecast on successful API call")
    void getFiveDayForecast() throws Exception {
        // configure mock client to return a successful response


        List<WeatherForecast> forecasts = weatherService.getFiveDayForecast(testPoint);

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

}
