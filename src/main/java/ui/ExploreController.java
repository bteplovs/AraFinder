package ui;

import data.model.Campsite;
import data.model.Difficulty;
import data.model.Hut;
import data.model.MapPoint;
import data.model.WalkingRoute;
import filter.FilterParameters;
import filter.FilterParametersBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.Duration;
import javafx.util.StringConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.CheckListView;
import org.controlsfx.control.PopOver;
import org.controlsfx.control.RangeSlider;
import org.jetbrains.annotations.NotNull;
import ui.utils.ImmutableNoopObservableValue;
import ui.utils.PopOverBuilder;

/** The controller for the data explore screen */
public class ExploreController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(ExploreController.class);

    private static final int MAX_DISTANCE_RANGE = 20;
    private static final double DEBOUNCE_SECONDS = 0.3;

    private final FilterParametersBuilder filterParametersBuilder = new FilterParametersBuilder();
    // Todo: these shouldn't be hardcoded in D3
    private final List<Difficulty> difficulties = List.of(Difficulty.values());
    // spotless:off
    private final List<String> facilities = List.of("BBQ", "Boat launching", "Cookers/electric stove", "Cooking", "Dump station", "Fire pit/place for campfires (except in fire bans)", "Heating", "Jetty", "Lighting", "Mattresses", "Non-powered/tent sites", "Phone", "Powered sites", "Shelter for cooking", "Shop", "Shower - cold", "Shower - hot", "Toilets", "Toilets - flush", "Toilets - non-flush", "Water from stream", "Water from tap - not treated", "Water from tap - treated", "Water supply", "Wheelchair accessible", "Wheelchair accessible with assistance", "boil before use", "suitable for drinking");
    private final List<String> regions = List.of("manawatu-whanganui", "nelson-tasman", "marlborough", "canterbury", "hawkes-bay", "northland", "otago", "west-coast", "taranaki", "east-coast", "bay-of-plenty", "wairarapa", "auckland", "southland", "central-north-island", "wellington-kapiti", "waikato", "coromandel", "fiordland", "chatham-islands"); // TODO: shouldn't be hard coded
    private final List<String> accessByValues = List.of("Campervan", "Car", "Caravan", "Boat", "Foot", "4WD", "Mountain bike");
    private final List<String> activities = List.of("Boating", "Walking and tramping", "Swimming", "Fishing", "Mountain biking", "Picnicking", "Kayaking and canoeing", "Horse riding", "Four wheel driving", "Hunting", "Bird and wildlife watching", "Diving and snorkelling", "Skiing and ski touring", "Rafting", "Caving", "Climbing", "Scenic driving", "Camping");
    // spotless:on
    private View selectedView = View.WALKING_ROUTE;

    public enum View {
        CAMPSITE {
            @Override
            public List<TableColumn<? extends MapPoint, ?>> getCols() {
                TableColumn<Campsite, String> nameCol = new TableColumn<>("Name");
                nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

                TableColumn<Campsite, String> regionCol = new TableColumn<>("Region");
                regionCol.setCellValueFactory(new PropertyValueFactory<>("region"));

                TableColumn<Campsite, String> facilitiesCol = new TableColumn<>("Facilities");
                facilitiesCol.setCellValueFactory(
                        campsiteStringCellDataFeatures ->
                                new SimpleStringProperty(
                                        String.join(
                                                ", ",
                                                campsiteStringCellDataFeatures
                                                        .getValue()
                                                        .getFacilities())));

                TableColumn<Campsite, String> activitiesCol = new TableColumn<>("Activities");
                activitiesCol.setCellValueFactory(
                        campsiteStringCellDataFeatures ->
                                new SimpleStringProperty(
                                        String.join(
                                                ", ",
                                                campsiteStringCellDataFeatures
                                                        .getValue()
                                                        .getActivities())));

                return List.of(nameCol, regionCol, facilitiesCol, activitiesCol);
            }

            @Override
            public List<String> visibleFilters() {
                return List.of("region", "facilities", "access", "activities");
            }

            @Override
            public String toString() {
                return "Campsites";
            }
        },
        HUT {
            @Override
            public List<TableColumn<? extends MapPoint, ?>> getCols() {
                TableColumn<Hut, String> nameCol = new TableColumn<>("Name");
                nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

                TableColumn<Hut, String> regionCol = new TableColumn<>("Region");
                regionCol.setCellValueFactory(new PropertyValueFactory<>("region"));

                TableColumn<Hut, String> facilitiesCol = new TableColumn<>("Facilities");
                facilitiesCol.setCellValueFactory(
                        hutStringCellDataFeatures ->
                                new SimpleStringProperty(
                                        String.join(
                                                ", ",
                                                hutStringCellDataFeatures
                                                        .getValue()
                                                        .getFacilities())));

                return List.of(nameCol, regionCol, facilitiesCol);
            }

            @Override
            public List<String> visibleFilters() {
                return List.of("region", "facilities");
            }

            @Override
            public String toString() {
                return "Huts";
            }
        },
        WALKING_ROUTE {
            @Override
            public List<TableColumn<? extends MapPoint, ?>> getCols() {
                TableColumn<WalkingRoute, String> nameCol = new TableColumn<>("Name");
                nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

                TableColumn<WalkingRoute, String> regionCol = new TableColumn<>("Region");
                regionCol.setCellValueFactory(new PropertyValueFactory<>("region"));

                TableColumn<WalkingRoute, String> difficultyCol = new TableColumn<>("Difficulty");
                difficultyCol.setCellValueFactory(new PropertyValueFactory<>("difficulty"));

                record FormattedNumberEntry(String display, int value)
                        implements ImmutableNoopObservableValue<FormattedNumberEntry>,
                                Comparable<FormattedNumberEntry> {
                    @Override
                    public String toString() {
                        return FormattedNumberEntry.this.display;
                    }

                    @Override
                    public int compareTo(@NotNull FormattedNumberEntry other) {
                        return Integer.compare(value, other.value);
                    }
                }
                TableColumn<WalkingRoute, FormattedNumberEntry> lengthCol =
                        new TableColumn<>("Length");
                lengthCol.setCellValueFactory(
                        cellData -> {
                            WalkingRoute route = cellData.getValue();
                            return new FormattedNumberEntry(
                                    String.format("%,dm", route.getLength()), route.getLength());
                        });

                TableColumn<WalkingRoute, FormattedNumberEntry> timeCol = new TableColumn<>("Time");
                timeCol.setCellValueFactory(
                        cellData -> {
                            WalkingRoute route = cellData.getValue();
                            int minTime = route.getMinTime(); // or whatever your getter is
                            int maxTime = route.getMaxTime();

                            if (minTime == maxTime) {
                                return new FormattedNumberEntry(formatMinutes(minTime), minTime);
                            } else {
                                return new FormattedNumberEntry(
                                        formatMinutes(minTime) + " to " + formatMinutes(maxTime),
                                        minTime);
                            }
                        });

                return List.of(nameCol, regionCol, difficultyCol, lengthCol, timeCol);
            }

            @Override
            public List<String> visibleFilters() {
                return List.of("distance", "region", "difficulty");
            }

            @Override
            public String toString() {
                return "Walks";
            }
        };

        public abstract List<TableColumn<? extends MapPoint, ?>> getCols();

        public abstract List<String> visibleFilters();
    }

    @FXML private ChoiceBox<View> viewChoiceBox;
    @FXML private Button uploadButton;
    @FXML private TextField textFilterTextField;
    @FXML private Button distanceFilterButton;
    @FXML private Button difficultyFilterButton;
    @FXML private Button regionFilterButton;
    @FXML private Button facilitiesFilterButton;
    @FXML private Button accessFilterButton;
    @FXML private Button activitiesFilterButton;

    @FXML private VBox tableContainerVbox;
    private TableView<? extends MapPoint> dataTableView;

    private Map<String, Button> filterMap = new HashMap<>();

    public ExploreController() {}

    @FXML private Text rowsLoadedText;

    // Suppress warning for casting dataTableView to tableView of specific type
    @SuppressWarnings("unchecked")
    private void updateData() {
        FilterParameters fp = filterParametersBuilder.build();
        switch (selectedView) {
            case CAMPSITE ->
                    ((TableView<Campsite>) dataTableView)
                            .setItems(FXCollections.observableArrayList(getDao().getCampsites(fp)));
            case HUT ->
                    ((TableView<Hut>) dataTableView)
                            .setItems(FXCollections.observableArrayList(getDao().getHuts(fp)));
            case WALKING_ROUTE ->
                    ((TableView<WalkingRoute>) dataTableView)
                            .setItems(
                                    FXCollections.observableArrayList(
                                            getDao().getWalkingRoutes(fp)));
        }
        updateRowsLoadedText();
    }

    @SuppressWarnings("unchecked")
    private <T extends MapPoint> void setTable(View view) {
        TableView<T> table = new TableView<>();

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No rows found"));

        VBox.setVgrow(table, Priority.ALWAYS);

        for (TableColumn<? extends MapPoint, ?> column : selectedView.getCols()) {
            TableColumn<T, ?> col = (TableColumn<T, ?>) column;
            col.setPrefWidth(150);
            table.getColumns().add(col);
        }

        table.setRowFactory(
                tv -> {
                    TableRow<T> row = new TableRow<>();
                    row.setOnMouseClicked(
                            event -> {
                                if (event.getClickCount() == 2 && !row.isEmpty()) {

                                    MapPoint selectedPoint = row.getItem();
                                    getNavigationManager()
                                            .setScreen(new DetailedViewController(selectedPoint));
                                }
                            });
                    return row;
                });

        tableContainerVbox.getChildren().clear();
        tableContainerVbox.getChildren().add(table);

        dataTableView = table;
    }

    /** parses a distance string into metres, for sorting */
    private static int distanceToMetres(String s) {
        s = s.replace(",", "").trim();
        if (s.endsWith("km"))
            return (int) (1000 * Double.parseDouble(s.substring(0, s.length() - 2)));
        if (s.endsWith("m")) return Integer.parseInt(s.substring(0, s.length() - 1));
        return Integer.parseInt(s); // assume its metres
    }

    /** parses a time string into minutes, for sorting */
    private static int timeToMinutes(String s) {
        s = s.split(" ")[0]; // only take the first one, if its formatted like '12h to 14h'. If its
        // not, this does nothing.
        if (s.endsWith("h")) return 60 * Integer.parseInt(s.substring(0, s.length() - 1));
        if (s.endsWith("m")) return Integer.parseInt(s.substring(0, s.length() - 1));
        return Integer.parseInt(s); // assume its in minutes
    }

    private void updateFilters() {
        for (Button button : filterMap.values()) {
            button.setDisable(true);
            button.setVisible(false);
            button.setManaged(false);
        }
        for (String key : selectedView.visibleFilters()) {
            Button button = filterMap.get(key);
            button.setDisable(false);
            button.setVisible(true);
            button.setManaged(true);
        }
    }

    @FXML
    private void initialize() {
        viewChoiceBox.setItems(FXCollections.observableArrayList(View.values()));
        viewChoiceBox.getSelectionModel().select(selectedView);
        viewChoiceBox
                .valueProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            if (newValue != null) {
                                selectedView = newValue;
                                setTable(newValue);
                                updateFilters();
                                updateData();
                            }
                        });

        uploadButton.setOnAction(
                event -> {
                    getNavigationManager().setScreen(new DataUploadController());
                });

        initialiseTableAndFilters();

        initialiseTextFilter();
        initialiseDistanceRangeFilter();
        initialiseCheckListFilter(
                difficultyFilterButton,
                "Difficulty",
                difficulties,
                filterParametersBuilder::difficultiesAnyOf);
        initialiseCheckListFilter(
                regionFilterButton, "Region", regions, filterParametersBuilder::regionsAnyOf);
        initialiseCheckListFilter(
                facilitiesFilterButton,
                "Facilities",
                facilities,
                filterParametersBuilder::facilitiesAnyOf);
        initialiseCheckListFilter(
                accessFilterButton,
                "Access",
                accessByValues,
                filterParametersBuilder::accessByAnyOf);
        initialiseCheckListFilter(
                activitiesFilterButton,
                "Activities",
                activities,
                filterParametersBuilder::activitiesAnyOf);
    }

    private void updateRowsLoadedText() {
        rowsLoadedText.setText(dataTableView.getItems().size() + " rows loaded");
    }

    private void initialiseTableAndFilters() {
        filterMap.put("distance", distanceFilterButton);
        filterMap.put("difficulty", difficultyFilterButton);
        filterMap.put("region", regionFilterButton);
        filterMap.put("facilities", facilitiesFilterButton);
        filterMap.put("access", accessFilterButton);
        filterMap.put("activities", activitiesFilterButton);

        setTable(selectedView);
        updateFilters();
        updateData();
    }

    /**
     * initialises the text filter box with debounce
     */
    private void initialiseTextFilter() {
        // Add debounce
        PauseTransition pause = new PauseTransition(Duration.seconds(DEBOUNCE_SECONDS));

        textFilterTextField
                .textProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            filterParametersBuilder.textQuery(newValue);
                            pause.setOnFinished(
                                    event -> {
                                        updateData();
                                        logger.info("Text: " + newValue);
                                    });
                            pause.playFromStart();
                        });
    }

    /**
     * Reusable method to initialise the filter dropdowns
     *
     * @param filterButton the button the Popup will come from
     * @param title        the title of the button and Popup
     * @param items        list of all selectable items
     * @param onApply      {@link Consumer} for when Apply button is clicked
     * @param <T>          the type of items in the checklist
     */
    private <T> void initialiseCheckListFilter(
            Button filterButton, String title, List<T> items, Consumer<List<T>> onApply) {

        CheckListView<T> checkListView = new CheckListView<>(FXCollections.observableList(items));

        PopOver popOver =
                PopOverBuilder.create()
                        .withTitle("Access Filter")
                        .withWidth(200)
                        .withHeight(300)
                        .withContent(checkListView)
                        .withActionButton(
                                "Apply",
                                event -> {
                                    List<T> checkedItems =
                                            checkListView.getCheckModel().getCheckedItems();
                                    logger.info("{}: {}", title, checkedItems);
                                    if (checkedItems.equals(items)) {
                                        onApply.accept(List.of());
                                    } else {
                                        onApply.accept(checkedItems);
                                        logger.info("{}: {}", title, checkedItems);
                                    }
                                    filterButton.setText(
                                            formatCheckListButtonText(
                                                    title,
                                                    items.stream().map(Object::toString).toList(),
                                                    checkListView
                                                            .getCheckModel()
                                                            .getCheckedItems()
                                                            .stream()
                                                            .map(Object::toString)
                                                            .toList()));
                                    updateData();
                                })
                        .build();

        filterButton
                .onActionProperty()
                .set(
                        event -> {
                            Platform.runLater(
                                    () -> {
                                        // Put it 5px below the bottom of the button
                                        Bounds bounds =
                                                filterButton.localToScreen(
                                                        filterButton.getBoundsInLocal());
                                        popOver.show(
                                                filterButton,
                                                bounds.getMinX(),
                                                bounds.getMaxY() + 5);
                                    });
                        });
    }

    /**
     * Initializes the distance filter button and its associated popup.
     */
    private void initialiseDistanceRangeFilter() {
        VBox popOverContentVBox = new VBox();

        Label distanceRangeLabel = new Label();
        distanceRangeLabel.setText(formatDistanceLabelText(0, MAX_DISTANCE_RANGE));
        RangeSlider distanceRangeSlider = getDistanceRangeSlider(distanceRangeLabel);

        popOverContentVBox.setSpacing(10);
        popOverContentVBox.getChildren().addAll(distanceRangeLabel, distanceRangeSlider);

        PopOver popOver =
                PopOverBuilder.create()
                        .withTitle("Distance Filter")
                        .withWidth(300)
                        .withContent(popOverContentVBox)
                        .withActionButton(
                                "Apply",
                                event -> {
                                    int minDistance = (int) distanceRangeSlider.getLowValue();
                                    int maxDistance = (int) distanceRangeSlider.getHighValue();
                                    filterParametersBuilder.minDistance(
                                            (double) minDistance
                                                    * 1000); // TODO: this logic should be handled
                                    // instead in filterParams. should
                                    // accept km.

                                    if (maxDistance == MAX_DISTANCE_RANGE) {
                                        filterParametersBuilder.maxDistance(null);
                                    } else {
                                        filterParametersBuilder.maxDistance(
                                                distanceRangeSlider.getHighValue()
                                                        * 1000); // TODO: this logic should be
                                        // handled instead in filterParams.
                                        // should accept km.
                                    }

                                    distanceFilterButton.setText(
                                            formatDistanceButtonText(minDistance, maxDistance));
                                    logger.info(
                                            "Min distance: "
                                                    + minDistance
                                                    + " Max distance: "
                                                    + maxDistance);
                                    updateData();
                                })
                        .build();

        distanceFilterButton.setText(formatDistanceButtonText(0, MAX_DISTANCE_RANGE));
        distanceFilterButton
                .onActionProperty()
                .set(
                        event -> {
                            Platform.runLater(
                                    () -> {
                                        // Put it 5px below the bottom of the button
                                        Bounds bounds =
                                                distanceFilterButton.localToScreen(
                                                        distanceFilterButton.getBoundsInLocal());
                                        popOver.show(
                                                distanceFilterButton,
                                                bounds.getMinX(),
                                                bounds.getMaxY() + 5);
                                    });
                        });
    }

    /**
     * Creates and configures the RangeSlider for the distance filter popup.
     *
     * @return a VBox containing the configured distance filter controls
     */
    private @NotNull RangeSlider getDistanceRangeSlider(Label distanceRangeLabel) {
        RangeSlider distanceRangeSlider = new RangeSlider();
        distanceRangeSlider.setShowTickLabels(true);
        distanceRangeSlider.setShowTickMarks(true);
        distanceRangeSlider.setSnapToTicks(true);

        distanceRangeSlider.setMajorTickUnit(3.0);
        distanceRangeSlider.setMinorTickCount(2);
        distanceRangeSlider.setBlockIncrement(1.0);

        // Set min max
        distanceRangeSlider.setMin(0);
        distanceRangeSlider.setMax(MAX_DISTANCE_RANGE);

        // Set initial values
        distanceRangeSlider.setLowValue(0);
        distanceRangeSlider.setHighValue(MAX_DISTANCE_RANGE);

        // change listener
        ChangeListener<Number> distanceRangeChangeListener =
                (obs, oldVal, newVal) -> {
                    int minDistance = (int) distanceRangeSlider.getLowValue();
                    int maxDistance = (int) distanceRangeSlider.getHighValue();

                    String labelText = formatDistanceLabelText(minDistance, maxDistance);

                    distanceRangeLabel.setText(labelText);
                };

        distanceRangeSlider.lowValueProperty().addListener(distanceRangeChangeListener);
        distanceRangeSlider.highValueProperty().addListener(distanceRangeChangeListener);

        distanceRangeSlider.setLabelFormatter(
                new StringConverter<>() {
                    @Override
                    public String toString(Number value) {
                        int intValue = value.intValue();
                        return intValue >= MAX_DISTANCE_RANGE
                                ? String.format("%d+", MAX_DISTANCE_RANGE)
                                : String.valueOf(intValue);
                    }

                    @Override
                    public Number fromString(String string) {
                        return String.format("%d+", MAX_DISTANCE_RANGE).equals(string)
                                ? MAX_DISTANCE_RANGE
                                : Integer.parseInt(string);
                    }
                });

        return distanceRangeSlider;
    }

    /**
     * Formats the distance range text for display in the popup label.
     *
     * @param min the minimum distance value in kilometers
     * @param max the maximum distance value in kilometers
     * @return formatted string describing the distance range (e.g., "Between 5 and 15 km")
     */
    private String formatDistanceLabelText(int min, int max) {
        if (min == MAX_DISTANCE_RANGE) {
            return String.format("More than %d km", MAX_DISTANCE_RANGE);
        } else if (max == MAX_DISTANCE_RANGE) {
            return String.format("Between %d and %d+ km", min, MAX_DISTANCE_RANGE);
        } else {
            return String.format("Between %d and %d km", min, max);
        }
    }

    /**
     * Formats the distance range text for display on the filter button.
     *
     * @param min the minimum distance value in kilometers
     * @param max the maximum distance value in kilometers
     * @return formatted string for button display (e.g., "Distance: 5–15 km")
     */
    private String formatDistanceButtonText(int min, int max) {
        if (min == MAX_DISTANCE_RANGE) {
            return String.format("Distance: %d+ km", MAX_DISTANCE_RANGE);
        } else if (max == MAX_DISTANCE_RANGE) {
            return String.format("Distance: %d–%d+ km", min, MAX_DISTANCE_RANGE);
        } else {
            return String.format("Distance: %d–%d km", min, max);
        }
    }

    /**
     * Formats the difficulty filter combo box title based on selected items.
     *
     * @param selected the observable list of selected difficulty levels
     * @return formatted string describing the selection (e.g., "Difficulty: All",
     * "Difficulty: Easy", "Difficulty: Easy, Medium")
     */
    private String formatCheckListButtonText(
            String title, List<String> all, List<String> selected) {
        if (selected.isEmpty() || selected.size() == all.size()) {
            return String.format("%s: All", title);
        } else if (selected.size() == 1) {
            return String.format("%s: %s", title, selected.getFirst());
        } else if (selected.size() <= 3) {
            return String.format("%s: %s", title, String.join(", ", selected));
        } else {
            return String.format("%s: %d+ selected", title, selected.size());
        }
    }

    /**
     * Converts a time given in total minutes into a human-readable string.
     * For example:<br>
     * - 135 minutes → "2h 15m" <br>
     * - 120 minutes → "2h"<br>
     * - 45 minutes → "45m"<br>
     *
     * @param totalMinutes the total number of minutes to format; must be non-negative
     * @return a string representing the duration in hours and minutes
     */
    public static String formatMinutes(int totalMinutes) {
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;

        if (hours > 0 && minutes > 0) {
            return hours + "h " + minutes + "m";
        } else if (hours > 0) {
            return hours + "h";
        } else {
            return minutes + "m";
        }
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/explore.fxml";
    }

    @Override
    public String getTitle() {
        return "Explore";
    }

    @Override
    public Screen getScreenId() {
        return Screen.EXPLORE;
    }
}
