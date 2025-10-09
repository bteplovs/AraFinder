package service.weather;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ForecastAnalyzerTest {

    private ForecastAnalyser forecastAnalyser;

    @BeforeEach
    void setUp() {
        forecastAnalyser = new ForecastAnalyser();
    }

    @Test
    void summaryDailyWithTypicalDataShouldReturnCorrectSummary() {

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDateTime todayTime = LocalDateTime.now();
        LocalDateTime tomorrowTime = LocalDateTime.now().plusDays(1);

        List<WeatherForecast> forecasts =
                List.of(
                        createForecast(today, todayTime, 5.0, 10.0, 0.0, 80, "Clouds", "04d"),
                        createForecast(today, todayTime, 8.0, 15.0, 1.2, 75, "Rain", "10d"),
                        createForecast(today, todayTime, 12.0, 18.0, 0.5, 70, "Clouds", "04d"),
                        createForecast(today, todayTime, 10.0, 16.0, 0.0, 85, "Clouds", "04d"),
                        createForecast(tomorrow, tomorrowTime, 10.0, 20.0, 0.0, 60, "Clear", "01d"),
                        createForecast(
                                tomorrow, tomorrowTime, 15.0, 25.0, 0.0, 55, "Clear", "01d"));

        List<DailyWeatherSummary> summaries = forecastAnalyser.summaryDaily(forecasts);

        assertThat(summaries).hasSize(2);

        DailyWeatherSummary todaySummary = summaries.get(0);
        assertThat(todaySummary.getDate()).isEqualTo(today);
        assertThat(todaySummary.getMinTemp()).isEqualTo(5.0);
        assertThat(todaySummary.getMaxTemp()).isEqualTo(18.0);
        assertThat(todaySummary.getTotalRain()).isEqualTo(1.7);
        assertThat(todaySummary.getDominantCondition()).isEqualTo("Clouds");

        DailyWeatherSummary tomorrowSummary = summaries.get(1);
        assertThat(tomorrowSummary.getDate()).isEqualTo(tomorrow);
        assertThat(tomorrowSummary.getMinTemp()).isEqualTo(10.0);
        assertThat(tomorrowSummary.getMaxTemp()).isEqualTo(25.0);
        assertThat(tomorrowSummary.getDominantIcon()).isEqualTo("01d");
    }

    @Test
    void summaryDailyWithEmptyListShouldReturnEmptyList() {
        List<DailyWeatherSummary> summaries =
                forecastAnalyser.summaryDaily(Collections.emptyList());
        assertThat(summaries).isEmpty();
    }

    @Test
    void summaryDailyWithEqualDominantConditionShouldReturnCorrectSummary() {

        LocalDate today = LocalDate.now();
        LocalDateTime todayTime = LocalDateTime.now();

        List<WeatherForecast> forecasts =
                List.of(
                        createForecast(today, todayTime, 10, 15, 0, 80, "Rain", "10d"),
                        createForecast(today, todayTime, 10, 15, 0, 80, "Rain", "10d"),
                        createForecast(today, todayTime, 10, 15, 0, 80, "Clouds", "04d"),
                        createForecast(today, todayTime, 10, 15, 0, 80, "Clouds", "04d"));

        List<DailyWeatherSummary> summaries = forecastAnalyser.summaryDaily(forecasts);

        assertThat(summaries.get(0).getDominantCondition()).isIn("Rain", "Clouds");
    }

    /**
     * Helper method to create WeatherForecast instances for testing.
     * Some are hardcoded as tests don't need all parameters
     */
    private WeatherForecast createForecast(
            LocalDate date,
            LocalDateTime dateTime,
            double tempMin,
            double tempMax,
            double rain,
            double humidity,
            String condition,
            String icon) {

        return new WeatherForecast.Builder()
                .date(date)
                .dateTime(dateTime)
                .temp((tempMin + tempMax) / 2)
                .tempMin(tempMin)
                .tempMax(tempMax)
                .feelsLike(15.0)
                .humidity(humidity)
                .pressure(1012)
                .windSpeed(15.0)
                .windDirection(180)
                .condition(condition)
                .icon(icon)
                .precipitationChance(50.0)
                .precipitationAmount(rain)
                .snowAmount(0.0)
                .cloudCover(75)
                .visibility(10000)
                .build();
    }
}
