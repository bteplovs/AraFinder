package ui;

import static service.weather.WeatherUtils.formatDayName;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
import service.weather.DailyWeatherSummary;
import service.weather.WeatherForecast;
import service.weather.WeatherUtils;

/**
 * Controller for Weather Charts
 */
public class WeatherChartsController extends ScreenController {

    @FXML private Label summaryWindLabel;
    @FXML private Label summarySunriseLabel;
    @FXML private Label summarySunsetLabel;
    @FXML private ProgressBar humidityBar;
    @FXML private Label summaryHumidityLabel;
    @FXML private Label summaryVisibilityLabel;
    @FXML private StackPane sunGauge;
    @FXML private Label summaryTempLabel;
    @FXML private Label summaryPressurelabel;
    @FXML private Label summaryLabel;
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

    private Arc backgroundArc;
    private Arc progressArc;
    private Circle sunDot;
    private double gaugeRadius = 80;

    private Map<String, XYChart.Series<Number, Number>> seriesMap = new LinkedHashMap<>();
    private final Map<String, Function<WeatherForecast, Number>> extractors = new HashMap<>();

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("h:mm a");

    public WeatherChartsController(
            DailyWeatherSummary selectedSummary, List<DailyWeatherSummary> allSummaries) {
        this.currentSummary = selectedSummary;
        this.allSummaries = allSummaries;
        this.currentIndex = allSummaries.indexOf(currentSummary);
    }

    @FXML
    public void initialize() {

        extractors.put("Temperature", WeatherForecast::getTemp);
        extractors.put("Wind Speed", WeatherForecast::getWindSpeed);
        extractors.put("Humidity", WeatherForecast::getHumidity);
        extractors.put("Pressure", wf -> (double) wf.getPressure());
        extractors.put("Rain", WeatherForecast::getPrecipitationAmount);
        extractors.put("Snow", WeatherForecast::getSnowAmount);

        for (String name : extractors.keySet()) {
            XYChart.Series<Number, Number> series = new XYChart.Series<>();
            series.setName(name);
            seriesMap.put(name, series);
        }

        chartTypeComboBox.getItems().addAll(seriesMap.keySet());
        chartTypeComboBox.getSelectionModel().selectFirst();

        chartTypeComboBox
                .valueProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            if (newValue != null) {
                                showSeries(newValue);
                            }
                        });

        xAxis.setAutoRanging(false);
        xAxis.setLowerBound(0);
        xAxis.setUpperBound(24);
        xAxis.setTickUnit(6);
        xAxis.setMinorTickCount(2);
        xAxis.setLabel("Time of Day");

        weatherChart.setAnimated(false);

        initSunGauge();
        displayCurrentDay();
    }

    /**
     * Initialises an Arc to represent progress throughout the day, works by laying a progress arc over a background one
     */
    private void initSunGauge() {
        backgroundArc = new Arc(0, 0, gaugeRadius, gaugeRadius, 180, -180); // top half
        backgroundArc.setType(ArcType.OPEN);
        backgroundArc.setStroke(Color.web("#D3D3D3"));
        backgroundArc.setStrokeWidth(12);
        backgroundArc.setStrokeLineCap(StrokeLineCap.ROUND);
        backgroundArc.setFill(null);

        progressArc = new Arc(0, 0, gaugeRadius, gaugeRadius, 180, 0); // will sweep CCW
        progressArc.setType(ArcType.OPEN);
        progressArc.setStroke(Color.ORANGE);
        progressArc.setStrokeWidth(12);
        progressArc.setStrokeLineCap(StrokeLineCap.ROUND);
        progressArc.setFill(null);

        sunDot = new Circle(6, Color.ORANGE);
        sunDot.setStroke(Color.web("#E07B00"));
        sunDot.setStrokeWidth(1.5);

        // draw background first, then progress, then dot
        sunGauge.getChildren().setAll(new Group(backgroundArc, progressArc, sunDot));
    }

    /**
     * Updates the sun gauge on the sunrise, sunset graph
     * @param sunrise the time of the sunrise
     * @param sunset the time of the sunset
     * @param now the current time
     */
    private void updateSunGauge(LocalDateTime sunrise, LocalDateTime sunset, LocalDateTime now) {
        if (progressArc == null) return;

        double total = Math.max(1, Duration.between(sunrise, sunset).toMinutes());
        double current = Duration.between(sunrise, now).toMinutes();
        double frac = Math.max(0, Math.min(1, current / total)); // 0..1

        // sweep along the top: start at 180° and go counter-clockwise
        progressArc.setStartAngle(180);
        progressArc.setLength(-180 * frac); // negative = CCW over the top

        // move sun dot to arc end
        double angleDeg = 180 - 180 * frac; // 180° (left) → 0° (right)
        double theta = Math.toRadians(angleDeg);
        double x = gaugeRadius * Math.cos(theta);
        double y = -gaugeRadius * Math.sin(theta); // negative y = up
        sunDot.setTranslateX(x);
        sunDot.setTranslateY(y);
    }

    /**
     * Displays the current day chart and the parameters on the summary cards
     */
    private void displayCurrentDay() {

        currentSummary = allSummaries.get(currentIndex);
        dateLabel.setText("Forecast for " + formatDayName(currentSummary.getDate()));
        summaryLabel.setText(formatDayName(currentSummary.getDate()) + "'s Summary");

        String selectedChart = chartTypeComboBox.getValue();
        if (selectedChart != null) {
            showSeries(selectedChart);
        }

        summaryTempLabel.setText(
                String.format(
                        "%.1f° / %.1f°", currentSummary.getMinTemp(), currentSummary.getMaxTemp()));
        summaryWindLabel.setText(String.format("%.1f km/h", currentSummary.getAverageWindSpeed()));
        summaryHumidityLabel.setText(String.format("%.0f%%", currentSummary.getAverageHumidity()));
        summaryPressurelabel.setText(
                String.format("%d hPa", (int) currentSummary.getAveragePressure()));
        summaryWindLabel.setText(
                String.format(
                        "%.1f km/h %s",
                        currentSummary.getAverageWindSpeed(),
                        WeatherUtils.formatWindDir(currentSummary.getAverageWindDirection())));
        summarySunriseLabel.setText(
                currentSummary.getSunrise().format(TIME_FORMATTER).toLowerCase());
        summarySunsetLabel.setText(currentSummary.getSunset().format(TIME_FORMATTER).toLowerCase());

        updateSunGauge(
                currentSummary.getSunrise(), currentSummary.getSunset(), LocalDateTime.now());

        humidityBar.setProgress(currentSummary.getAverageHumidity() / 100.0);
        summaryHumidityLabel.setText(
                String.format("%d%%", Math.round(currentSummary.getAverageHumidity())));

        summaryVisibilityLabel.setText(
                String.format("%d km", Math.round(currentSummary.getVisibility() / 1000.0)));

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

    /**
     * Shows the series
     * @param name of the series
     */
    private void showSeries(String name) {

        XYChart.Series<Number, Number> series = seriesMap.get(name);
        if (series == null) {
            return;
        }

        weatherChart.getData().setAll(List.of(series));

        updateSeries(series, extractors.get(name));

        yAxis.setLabel(name);

        if ("Pressure".equals(name)) {
            yAxis.setAutoRanging(false);
            yAxis.setLowerBound(980);
            yAxis.setUpperBound(1050);
            yAxis.setTickUnit(10);
        } else {
            yAxis.setAutoRanging(true);
        }
    }

    /**
     * Updates the y values for current day in a given series
     * @param series the series
     * @param extractor the extractor function
     */
    private void updateSeries(
            XYChart.Series<Number, Number> series, Function<WeatherForecast, Number> extractor) {

        List<WeatherForecast> intervals = currentSummary.getIntervals();

        if (intervals == null) {
            return;
        }

        series.getData().clear();

        for (WeatherForecast interval : intervals) {
            int hr = interval.getDateTime().getHour();
            series.getData().add(new XYChart.Data<>(hr, extractor.apply(interval)));
        }

        if (!series.getData().isEmpty()) {
            Number firstValue = series.getData().get(0).getYValue();
            Number lastValue = series.getData().get(series.getData().size() - 1).getYValue();

            if (series.getData().get(0).getXValue().intValue() != 0) {
                series.getData().add(0, new XYChart.Data<>(0, firstValue));
            }

            if (series.getData().get(series.getData().size() - 1).getXValue().intValue() != 24) {
                series.getData().add(new XYChart.Data<>(24, lastValue));
            }
        }
    }

    @FXML
    public void goBackAction() {
        getNavigationManager().navigateToPreviousScreen();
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
