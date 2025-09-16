package ui;

import service.WeatherService;
import weather.DailyWeatherSummary;
import weather.ForecastAnalyser;
import weather.OpenWeatherMapClient;
import data.Point;


import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.text.DecimalFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;


public class WeatherForecastController extends ScreenController {


    @FXML
    private ListView<DailyWeatherSummary> daysList;

    private final WeatherService service = new WeatherService(new OpenWeatherMapClient());
    private final ForecastAnalyser forecastAnalyser = new ForecastAnalyser();
    // hard coded to here for now
    private Point currentPoint = new Point(172.6363, -43.5321);

    private static final DecimalFormat dp = new DecimalFormat("0.0");
    private static String oneDp(double v) { return dp.format(v); }

    @FXML
    private void initialize() {
        setUpListCellFactory();
        fetchWeatherData();
    }

    /**
     * fetches the weather Data
     */
    private void fetchWeatherData() {
        daysList.setDisable(true);
        daysList.getItems().clear(); //clear old data

        Task<List<DailyWeatherSummary>> fetchTask = new Task<>() {
            @Override
            protected List<DailyWeatherSummary> call() throws Exception {

                var threeHourIntervals = service.getFiveDayThreeHourForecast(currentPoint);
                return forecastAnalyser.summaryDaily(threeHourIntervals);
            }
        };

        fetchTask.setOnSucceeded(event -> {
            List<DailyWeatherSummary> forecasts = fetchTask.getValue();
            daysList.getItems().setAll(forecasts);
            daysList.getSelectionModel().selectFirst();
            daysList.setDisable(false);
        });

        // if task fails
        fetchTask.setOnFailed(event -> {
            Throwable throwable = fetchTask.getException();
            System.out.println("Weather fetch failed");
            throwable.printStackTrace();
            daysList.setDisable(false);
        });

        new Thread(fetchTask).start();
    }

    /**
     * intializes the javafx nodes and sets their stylings
     */
    private void setUpListCellFactory() {
        daysList.setCellFactory(listView -> new ListCell<DailyWeatherSummary>() {

            // standard view
            private final HBox collapsedPane = new HBox(12);
            private final ImageView icon = new ImageView();
            private final Label day = new Label();
            private final Region spacer = new Region();
            private final Label minMax = new Label();
            // expanded view
            private final VBox expandedPane = new VBox(12);
            private final HBox expandedTop = new HBox(20);
            private final ImageView expandedIcon = new ImageView();
            private final VBox expandedDetails = new VBox(4);
            private final Label expandedDay = new Label();
            private final Label expandedTemp = new Label();
            private final Label expandedCondition = new Label();
            private final Region expandedSpacer = new Region();
            private final VBox expandedExtras = new VBox(8);
            private final Label expandedMinMax = new Label();
            private final Label expandedWind = new Label();
            private final Label expandedRain = new Label();

            private final BorderPane cellRoot = new BorderPane();


            // initialiser block
            {
                icon.setFitHeight(32);
                icon.setFitWidth(32);
                day.setStyle("-fx-font-size: 16px;");
                minMax.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
                HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
                collapsedPane.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                collapsedPane.getChildren().addAll(icon, day, spacer, minMax);

                expandedIcon.setFitHeight(64.0);
                expandedIcon.setFitWidth(64.0);
                expandedDay.setStyle(expandedDay.getStyle() + "; -fx-text-fill: -fx-text-base-color;");
                expandedTemp.setStyle(expandedTemp.getStyle() + "; -fx-text-fill: -fx-text-base-color;");
                expandedCondition.setStyle(expandedCondition.getStyle() + "; -fx-text-fill: -fx-text-base-color;");
                expandedMinMax.setStyle(expandedMinMax.getStyle() + "; -fx-text-fill: -fx-text-base-color;");
                expandedWind.setStyle(expandedWind.getStyle() + "; -fx-text-fill: -fx-text-base-color;");
                expandedRain.setStyle(expandedRain.getStyle() + "; -fx-text-fill: -fx-text-base-color;");

                HBox.setHgrow(expandedSpacer, javafx.scene.layout.Priority.ALWAYS);


                expandedDetails.getChildren().addAll(expandedDay, expandedTemp, expandedCondition);
                expandedDetails.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                expandedExtras.getChildren().addAll(expandedMinMax, expandedWind, expandedRain);
                expandedExtras.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
                expandedTop.getChildren().addAll(expandedIcon, expandedDetails, expandedSpacer, expandedExtras);
                expandedTop.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                expandedPane.getChildren().add(expandedTop);
                expandedPane.setStyle("-fx-background-color: white; -fx-padding: 24; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);");

                cellRoot.setCenter(collapsedPane);
                setPrefHeight(Region.USE_COMPUTED_SIZE);

                // --- Logic to switch between views ---

            }

            /**
             * updates the Icons based on the weather summary
             * @param summary Weather summary
             * @param empty boolean value of if the DailyWeatherSummary is empty or not
             */
            @Override
            protected void updateItem(DailyWeatherSummary summary, boolean empty) {
                super.updateItem(summary, empty);
                if (empty || summary == null) {
                    setGraphic(null);
                } else {
                    icon.setImage(loadIcon(summary.getDominantIcon()));
                    day.setText(formatDayName(summary.getDate()));
                    minMax.setText(oneDp(summary.getMinTemp()) + "° / " + oneDp(summary.getMaxTemp()) + "°");

                    // --- Populate Expanded View Data ---
                    expandedDay.setText(formatDayName(summary.getDate()));
                    expandedIcon.setImage(loadIcon(summary.getDominantIcon()));
                    expandedTemp.setText(oneDp(summary.getMaxTemp()) + "°");  // TODO: change maybe?
                    expandedCondition.setText(summary.getDominantCondition());
                    //String compassDir = formatWindDir(summary.get());
                    expandedWind.setText(oneDp(summary.getAverageWindSpeed()) + " km/h ");
                    expandedRain.setText(oneDp(summary.getTotalRain()) + "mm");
                    expandedMinMax.setText(oneDp(summary.getMinTemp()) + "° / " + oneDp(summary.getMaxTemp()) + "°");

                    // --- Set the correct initial view ---
                    cellRoot.setCenter(isSelected() ? expandedPane : collapsedPane);
                    setText(null);
                    setGraphic(cellRoot);
                }
            }
        });
    }

    /**
     * format the day name
     * @param date
     * @return string of the day
     */
    private String formatDayName(LocalDate date) {
        if (date.isEqual(LocalDate.now())) {
            return "Today";
        }
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    /**
     * calculates wind direction based on degree
     * @param degrees
     * @return Compass directions
     */
    private String formatWindDir(int degrees) {
        String[] directions = {"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"};
        int index = (int) Math.round(((double) degrees % 360) / 22.5);
        return directions[index % 16];
    }

    /**
     * Loads icon images and stores them in dedicated folder
     * @param iconId
     * @return Image object
     */
    private Image loadIcon(String iconId) {
        String dayId = toDayIcon(iconId);
        if (dayId == null || dayId.isBlank()) return null;
        String path = "/assets/weather/" + dayId + "@2x.png";
        return new Image(path, true);
    }

    /**
     * Converts any Icon to the day version
     * @param id
     * @return String id of the picture
     */
    private String toDayIcon(String id) {
        if (id == null || id.length() < 3) return id;
        // icon codes are like "01d" / "01n"
        char last = id.charAt(id.length() - 1);
        if (last == 'n') return id.substring(0, id.length() - 1) + 'd';
        return id;
    }


    /* Screen Controller Overrides */
    @Override
    public String getFxmlFile() {
        return "/fxml/WeatherForecast.fxml";
    }

    @Override
    public String getTitle() {
        return "WEATHER";
    }

    @Override
    public Screen getScreenId() {
        return Screen.WEATHER;
    }
}
