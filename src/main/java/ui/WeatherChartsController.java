package ui;

import static service.weather.WeatherUtils.formatDayName;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javafx.fxml.FXML;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import service.weather.DailyWeatherSummary;
import service.weather.WeatherForecast;

public class WeatherChartsController extends ScreenController {

    @FXML private Label dateLabel;
    @FXML private AreaChart<Number, Number> weatherChart;
    @FXML private NumberAxis xAxis;
    @FXML private NumberAxis yAxis;
    @FXML private Button prevDayButton;
    @FXML private Button nextDayButton;
    @FXML private ComboBox<String> chartTypeComboBox;
    private DailyWeatherSummary currentSummary;
    private int currentIndex;
    private final List<DailyWeatherSummary> allSummaries;
    private Map<String, Runnable> chartActions;

    public WeatherChartsController(
            DailyWeatherSummary selectedSummary, List<DailyWeatherSummary> allSummaries) {
        this.currentSummary = selectedSummary;
        this.allSummaries = allSummaries;
        this.currentIndex = allSummaries.indexOf(currentSummary);
    }

    @FXML
    public void initialize() {

        chartActions = new HashMap<>();
        chartActions.put("Temperature", this::showTemperatureChart);
        chartActions.put("Wind", this::showWindChart);
        chartActions.put("Rain", this::showRainChart);

        chartTypeComboBox.getItems().addAll("Temperature", "Wind", "Rain");
        chartTypeComboBox.getSelectionModel().selectFirst();

        chartTypeComboBox
                .getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            if (newValue != null) {
                                chartActions.get(newValue).run();
                            }
                        });

        xAxis.setAutoRanging(false);
        xAxis.setLowerBound(0);
        xAxis.setUpperBound(24);
        xAxis.setTickUnit(6);
        xAxis.setMinorTickCount(2);

        displayCurrentDay();
    }

    private void displayCurrentDay() {

        currentSummary = allSummaries.get(currentIndex);
        dateLabel.setText("Forecast for " + formatDayName(currentSummary.getDate()));

        String selectedChart = chartTypeComboBox.getValue();
        if (selectedChart != null) {
            chartActions.get(selectedChart).run();
        }

        prevDayButton.setDisable(currentIndex == 0);
        nextDayButton.setDisable(currentIndex == allSummaries.size() - 1);
    }

    @FXML
    private void showPreviousDay() {
        if (currentIndex > 0) {
            currentIndex--;
            displayCurrentDay();
        }
    }

    @FXML
    private void showNextDay() {
        if (currentIndex < (allSummaries.size() - 1)) {
            currentIndex++;
            displayCurrentDay();
        }
    }

    // TODO: add more parameters for graphs
    @FXML
    void showTemperatureChart() {
        updateChart("Temperature", "Temperature (C*)", WeatherForecast::getTemp);
    }

    @FXML
    void showWindChart() {
        updateChart("Wind Speed", "Wind Speed (km/h)", WeatherForecast::getWindSpeed);
    }

    @FXML
    void showRainChart() {
        updateChart("Rain fall", "Rain for 3h (mm)", WeatherForecast::getPrecipitationAmount);
    }

    private void updateChart(
            String titleName, String yAxisLabel, Function<WeatherForecast, Number> function) {
        weatherChart.getData().clear();
        yAxis.setLabel(yAxisLabel);

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(titleName);

        List<WeatherForecast> intervals = currentSummary.getIntervals();

        if (intervals != null && !intervals.isEmpty()) {

            WeatherForecast first = intervals.getFirst();
            Number startVal = function.apply(first);
            series.getData().add(new XYChart.Data<>(0, startVal));

            for (WeatherForecast interval : intervals) {
                int hr = interval.getDateTime().getHour();
                Number val = function.apply(interval);
                series.getData().add(new XYChart.Data<>(hr, val));
            }

            WeatherForecast last = intervals.getLast();
            Number endVal = function.apply(last);
            series.getData().add(new XYChart.Data<>(24, endVal));
        }

        weatherChart.getData().add(series);
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/weatherCharts.fxml";
    }

    @Override
    public String getTitle() {
        return "Weather Charts";
    }

    @Override
    public Screen getScreenId() {
        return Screen.WEATHER_CHART;
    }
}
