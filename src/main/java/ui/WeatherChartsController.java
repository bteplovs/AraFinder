package ui;

import javafx.css.converter.StringConverter;
import javafx.fxml.FXML;

import javafx.fxml.FXML;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import service.weather.DailyWeatherSummary;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;
import service.weather.WeatherForecast;

import static service.weather.WeatherUtils.formatDayName;

public class WeatherChartsController extends ScreenController {

    @FXML
    private Label dateLabel;
    @FXML
    private AreaChart<Number, Number> weatherChart;
    @FXML
    private NumberAxis xAxis;
    @FXML
    private NumberAxis yAxis;

    private final DailyWeatherSummary summary;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("ha");

    public WeatherChartsController(DailyWeatherSummary summary) {
        this.summary = summary;
    }

    @FXML
    public void initialize() {
        dateLabel.setText("Forecast for " + formatDayName(summary.getDate()));

        xAxis.setAutoRanging(false);
        xAxis.setLowerBound(0);
        xAxis.setUpperBound(24);
        xAxis.setTickUnit(6);
        xAxis.setMinorTickCount(2);

        showTemperatureChart();
    }


    //TODO: add more parameters
    @FXML
    void showTemperatureChart() {
        updateChart(
                "Temperature",
                "Temperature (C*)",
                WeatherForecast::getTemp
        );
    }

    @FXML
    void showWindChart() {
        updateChart(
                "Wind Speed",
                "Wind Speed (km/h)",
                WeatherForecast::getWindSpeed
        );
    }


    @FXML
    void showRainChart() {
        updateChart(
                "Rain fall",
                "Rain for 3h (mm)",
                WeatherForecast::getPrecipitationAmount
        );
    }

    private void updateChart(String titleName, String yAxisLabel, Function<WeatherForecast, Number> function) {
        weatherChart.getData().clear();
        yAxis.setLabel(yAxisLabel);

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(titleName);

        List<WeatherForecast> intervals = summary.getIntervals();

        if (intervals != null) {

            WeatherForecast first = intervals.get(0);
            Number startVal = function.apply(first);
            series.getData().add(new XYChart.Data<>(0, startVal));

            for (WeatherForecast interval : intervals) {
                int hr = interval.getDateTime().getHour();
                Number val = function.apply(interval);
                series.getData().add(new XYChart.Data<>(hr, val));
            }

            WeatherForecast last = intervals.get(intervals.size() - 1);
            Number endVal = function.apply(last);
            series.getData().add(new XYChart.Data<>(24, endVal));
        }



        weatherChart.getData().add(series);
    }

    @Override
    public String getFxmlFile() { return "/fxml/weatherCharts.fxml"; }

    @Override
    public String getTitle() { return "Weather Charts"; }

    @Override
    public Screen getScreenId() { return Screen.WEATHER_CHART; }
}
