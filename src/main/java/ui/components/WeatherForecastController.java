package ui.components;

import static service.weather.WeatherUtils.*;

import ai.onnxruntime.OrtException;
import data.model.Point;
import java.io.IOException;
import java.text.DecimalFormat;
import java.time.Clock;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.binding.Bindings;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.weather.DailyWeatherSummary;
import service.weather.ForecastAnalyser;
import service.weather.OpenWeatherMapClient;
import service.weather.WeatherService;

/** The controller for the weather forecast embedded in the detailed view screen */
public class WeatherForecastController {

    private static final Logger logger = LogManager.getLogger(WeatherForecastController.class);

    @FXML private ListView<DailyWeatherSummary> daysListView;
    @FXML private Button setApiKey;
    @FXML private Label poweredByLabel;

    private final WeatherService service = new WeatherService(new OpenWeatherMapClient());
    private final Clock clock = Clock.systemUTC();
    private final ForecastAnalyser forecastAnalyser = new ForecastAnalyser();
    private Point location;

    private static final DecimalFormat dp = new DecimalFormat("0.0");

    private static String oneDp(double v) {
        return dp.format(v);
    }

    private Consumer<DailyWeatherSummary> onDayDoubleClicked;

    public void setOnDayDoubleClicked(Consumer<DailyWeatherSummary> onDayDoubleClicked) {
        this.onDayDoubleClicked = onDayDoubleClicked;
    }

    private static final double COLLAPSED_HEIGHT = 50;
    private static final double EXPANDED_HEIGHT = 130;

    @FXML
    private void initialize() {
        setUpListCellFactory();
    }

    /**
     * Fetches the weather Data
     */
    public void loadWeatherData(Point point) {
        this.location = point;

        if (point.getElevation() >= WeatherService.ALPINE_THRESHOLD_M) {
            poweredByLabel.setText("Powered by AraFinder");
        }

        daysListView.getItems().clear();

        if (!OpenWeatherMapClient.hasApiKey()) {
            daysListView.setMaxHeight(60);
            daysListView.setPlaceholder(new Label("OpenWeather API Key required!"));
            return;
        }
        daysListView.setDisable(true);
        daysListView.setPlaceholder(new Label("Weather data loading... "));

        daysListView
                .maxHeightProperty()
                .bind(
                        Bindings.size(daysListView.getItems())
                                .multiply(
                                        COLLAPSED_HEIGHT
                                                + 5) // PLUS 5 FOR RANDOM JAVAFX SPACING THAT IS
                                // APPLIED :/
                                .add(EXPANDED_HEIGHT - COLLAPSED_HEIGHT));

        Task<List<DailyWeatherSummary>> fetchTask =
                new Task<>() {

                    @Override
                    protected List<DailyWeatherSummary> call() {
                        try {
                            List<DailyWeatherSummary> summaryList =
                                    service.getAlpineForecast(point, clock);
                            if (summaryList.isEmpty()) {
                                throw new RuntimeException("No daily weather data found!");
                            }
                            return summaryList;
                        } catch (OrtException e) {
                            throw new RuntimeException(e);
                        }
                    }
                };

        fetchTask.setOnSucceeded(
                e -> {
                    List<DailyWeatherSummary> dailyWeatherSummaryList = fetchTask.getValue();
                    daysListView.getItems().setAll(dailyWeatherSummaryList);
                    daysListView.getSelectionModel().selectFirst();
                    daysListView.setDisable(false);
                });

        fetchTask.setOnFailed(
                e -> {
                    Throwable ex = fetchTask.getException();
                    Throwable cause = ex.getCause();
                    if (cause instanceof OrtException) {
                        logger.warn("ONNX Inference Failed", ex);
                    } else {
                        logger.warn("Weather data loading failed for point " + point);
                    }
                    daysListView.setPlaceholder(
                            new Label("Something went wrong loading weather data!"));
                    daysListView.setDisable(false);
                });

        Thread thread = new Thread(fetchTask);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Sets up the javafx nodes and sets their styling
     */
    private void setUpListCellFactory() {
        daysListView.setCellFactory(
                listView ->
                        new ListCell<>() {

                            // standard view
                            private final HBox collapsedPane = new HBox(12);
                            private final ImageView icon = new ImageView();
                            private final Label day = new Label();
                            private final Region spacer = new Region();
                            private final Label minMax = new Label();
                            // expanded view
                            private final HBox expandedPane = new HBox(12);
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

                            {
                                icon.setFitHeight(32);
                                icon.setFitWidth(32);
                                HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
                                collapsedPane.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                                collapsedPane.getChildren().addAll(icon, day, spacer, minMax);

                                expandedIcon.setFitHeight(64.0);
                                expandedIcon.setFitWidth(64.0);

                                HBox.setHgrow(expandedSpacer, javafx.scene.layout.Priority.ALWAYS);

                                expandedDetails
                                        .getChildren()
                                        .addAll(expandedDay, expandedTemp, expandedCondition);
                                expandedDetails.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                                expandedExtras
                                        .getChildren()
                                        .addAll(expandedMinMax, expandedWind, expandedRain);
                                expandedExtras.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

                                expandedPane
                                        .getChildren()
                                        .addAll(
                                                expandedIcon,
                                                expandedDetails,
                                                expandedSpacer,
                                                expandedExtras);

                                expandedPane.getChildren().add(expandedTop);
                                expandedPane.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                                cellRoot.setCenter(collapsedPane);
                                setPrefHeight(Region.USE_COMPUTED_SIZE);

                                cellRoot.setOnMouseClicked(
                                        e -> {
                                            if (e.getClickCount() == 2 && !isEmpty()) {
                                                if (onDayDoubleClicked != null) {
                                                    onDayDoubleClicked.accept(getItem());
                                                }
                                            }
                                        });
                            }

                            /**
                             * Updates the Icons based on the weather summary
                             *
                             * @param summary Weather summary
                             * @param empty   boolean value of if the DailyWeatherSummary is empty or not
                             */
                            @Override
                            protected void updateItem(DailyWeatherSummary summary, boolean empty) {
                                super.updateItem(summary, empty);
                                if (empty || summary == null) {
                                    setGraphic(null);
                                } else {
                                    int index = getIndex();
                                    int lastIndex = getListView().getItems().size() - 1;

                                    if (index == 0) {
                                        setStyle("-fx-border-radius: 10 10 0 0; ");
                                    } else if (index == lastIndex) {
                                        setStyle(
                                                "-fx-border-radius: 0 0 10 10; -fx-background-radius: 0 0 10 10;");
                                    }

                                    icon.setImage(loadIcon(summary.getDominantIcon()));
                                    day.setText(formatDayName(summary.getDate()));
                                    minMax.setText(
                                            oneDp(summary.getMinTemp())
                                                    + "° / "
                                                    + oneDp(summary.getMaxTemp())
                                                    + "°");

                                    // --- Populate Expanded View Data ---
                                    expandedDay.setText(formatDayName(summary.getDate()));
                                    expandedIcon.setImage(loadIcon(summary.getDominantIcon()));
                                    expandedTemp.setText(
                                            oneDp(summary.getMaxTemp())
                                                    + "°"); // TODO: change maybe to average?
                                    expandedCondition.setText(summary.getDominantCondition());
                                    // TODO: figure out best way to determine wind dir for a day
                                    // currently average
                                    expandedWind.setText(
                                            oneDp(summary.getAverageWindSpeed())
                                                    + " km/h  "
                                                    + formatWindDir(
                                                            summary.getAverageWindDirection()));
                                    expandedRain.setText(
                                            oneDp(summary.getTotalRain()) + "mm of rain");
                                    expandedMinMax.setText(
                                            oneDp(summary.getMinTemp())
                                                    + "° / "
                                                    + oneDp(summary.getMaxTemp())
                                                    + "°");

                                    // --- Set the correct initial view ---
                                    cellRoot.setCenter(isSelected() ? expandedPane : collapsedPane);
                                    setPrefHeight(
                                            isSelected() ? EXPANDED_HEIGHT : COLLAPSED_HEIGHT);

                                    setText(null);
                                    setGraphic(cellRoot);
                                }
                            }
                        });
    }

    public List<DailyWeatherSummary> getDailySummaries() {
        return daysListView.getItems();
    }

    @FXML
    private void onSetApiKey() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/setApiKeyPopup.fxml"));
        Stage stage = new Stage();
        fxmlLoader.setController(new SetApiKeyController(stage));
        Parent root = fxmlLoader.load();
        Scene scene = new Scene(root);
        scene.setOnKeyReleased(
                (keyEvent) -> {
                    if (keyEvent.getCode() == KeyCode.ESCAPE) stage.close();
                });
        stage.focusedProperty()
                .addListener(
                        (_o, _b, focused) -> {
                            if (!focused) stage.close();
                        });
        stage.setTitle("Set OpenWeather API Key");
        stage.setScene(scene);
        stage.show();
    }

    private class SetApiKeyController {
        private final Stage stage;
        @FXML private TextField apiKey;

        public SetApiKeyController(Stage stage) {
            this.stage = stage;
        }

        @FXML
        void onSubmit() {
            String key = apiKey.getText();
            if (!key.isBlank()) {
                OpenWeatherMapClient.setApiKey(key);
                loadWeatherData(location);
            }
            stage.close();
        }
    }
}
