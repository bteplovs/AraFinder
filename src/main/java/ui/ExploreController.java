package ui;

import data.*;
import filter.FilterParameters;
import filter.FilterParametersBuilder;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import ui.utils.PopOverBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class ExploreController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(ExploreController.class);

    private static final int MAX_DISTANCE_RANGE = 20;

    private final FilterParametersBuilder filterParametersBuilder = new FilterParametersBuilder();
    private final List<Difficulty> difficulties = List.of(Difficulty.values());
    private final List<String> facilities = List.of("fire-pit", "toilet", "shower");
    private final List<String> regions = List.of("manawatu-whanganui", "nelson-tasman", "marlborough", "canterbury", "hawkes-bay", "northland", "otago", "west-coast", "taranaki", "east-coast", "bay-of-plenty", "wairarapa", "auckland", "southland", "central-north-island", "wellington-kapiti", "waikato", "coromandel", "fiordland", "chatham-islands"); // TODO: shouldn't be hard coded
    private final List<String> accessByValues = List.of("Campervan", "Car", "Caravan");
    private final List<String> activities = List.of("hiking", "fishing", "swimming");

    private View selectedView = View.WALKING_ROUTE;

    public enum View {
        CAMPSITE {

            ObservableList<Campsite> items = FXCollections.observableArrayList();;
            private final TableView<Campsite> table = new TableView<>(items);

            {
                TableColumn<Campsite, String> nameCol = new TableColumn<>("Name");
                nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

                TableColumn<Campsite, String> regionCol = new TableColumn<>("Region");
                regionCol.setCellValueFactory(new PropertyValueFactory<>("region"));


                TableColumn<Campsite, String> facilitiesCol = new TableColumn<>("Facilities");
                facilitiesCol.setCellValueFactory(new PropertyValueFactory<>("facilities"));


                TableColumn<Campsite, String> activitiesCol = new TableColumn<>("Activities");
                activitiesCol.setCellValueFactory(new PropertyValueFactory<>("activities"));

                table.getColumns().addAll(List.of(nameCol, regionCol, facilitiesCol, activitiesCol));
                table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
                VBox.setVgrow(table, Priority.ALWAYS);
            }

            @Override
            public TableView<Campsite> getTable() {
                table.setRowFactory(tv -> {
                    TableRow<Campsite> row = new TableRow<>();
                    row.setOnMouseClicked(event -> {
                        if (event.getClickCount() == 2 && !row.isEmpty()) {
                            Campsite campsite = row.getItem();
                            // You still need navigation manager here - see solutions below
                            navigationManager.setScreen(new MapController());
                        }
                    });
                    return row;
                });
                return table;
            }

            @Override
            public void setData(Dao dao, FilterParameters filterParameters) {
                List<Campsite> freshData = dao.getCampsites(filterParameters);
                items.setAll(freshData);
            }


            @Override
            public List<String> visibleFilters() {
                return List.of("region", "facilities", "access", "activities");
            }

            @Override
            public String toString() {
                return "Campsites";
            }

            @Override
            public int getNumberOfRows() {
                return items.size();
            }
        }, HUT {
            ObservableList<Hut> items = FXCollections.observableArrayList();;
            private final TableView<Hut> table = new TableView<>(items);

            {
                TableColumn<Hut, String> nameCol = new TableColumn<>("Name");
                nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

                TableColumn<Hut, String> regionCol = new TableColumn<>("Region");
                regionCol.setCellValueFactory(new PropertyValueFactory<>("region"));

                TableColumn<Hut, String> facilitiesCol = new TableColumn<>("Facilities");
                facilitiesCol.setCellValueFactory(new PropertyValueFactory<>("facilities"));

                table.getColumns().addAll(List.of(nameCol,regionCol, facilitiesCol));
                table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
                VBox.setVgrow(table, Priority.ALWAYS);
            }

            @Override
            public TableView<Hut> getTable() {
                table.setRowFactory(tv -> {
                    TableRow<Hut> row = new TableRow<>();
                    row.setOnMouseClicked(event -> {
                        if (event.getClickCount() == 2 && !row.isEmpty()) {
                            Hut hut = row.getItem();
                            // You still need navigation manager here - see solutions below
                            navigationManager.setScreen(new MapController());
                        }
                    });
                    return row;
                });
                return table;
            }

            @Override
            public void setData(Dao dao, FilterParameters filterParameters) {
                List<Hut> freshData = dao.getHuts(filterParameters);
                items.setAll(freshData);
            }


            @Override
            public List<String> visibleFilters() {
                return List.of("region", "facilities" );
            }

            @Override
            public String toString() {
                return "Huts";
            }

            @Override
            public int getNumberOfRows() {
                return items.size();
            }
        }, WALKING_ROUTE {

            ObservableList<WalkingRoute> items = FXCollections.observableArrayList();;
            private final TableView<WalkingRoute> table = new TableView<>(items);

            {
                TableColumn<WalkingRoute, String> nameCol = new TableColumn<>("Name");
                nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

                TableColumn<WalkingRoute, String> regionCol = new TableColumn<>("Region");
                regionCol.setCellValueFactory(new PropertyValueFactory<>("region"));

                TableColumn<WalkingRoute, String> difficultyCol = new TableColumn<>("Difficulty");
                difficultyCol.setCellValueFactory(new PropertyValueFactory<>("difficulty"));

                TableColumn<WalkingRoute, String> lengthCol = new TableColumn<>("Length");
                lengthCol.setCellValueFactory(cellData -> {
                    WalkingRoute route = cellData.getValue();
                    return new SimpleStringProperty(String.format("%,dm", route.getLength()));
                });

                TableColumn<WalkingRoute, String> timeCol = new TableColumn<>("Time");
                timeCol.setCellValueFactory(cellData -> {
                    WalkingRoute route = cellData.getValue();
                    int minTime = route.getMinTime(); // or whatever your getter is
                    int maxTime = route.getMaxTime();
                    return new SimpleStringProperty(minTime + "-" + maxTime + " mins");
                });

                table.getColumns().addAll(List.of(nameCol, regionCol, difficultyCol, lengthCol, timeCol));
                table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
                VBox.setVgrow(table, Priority.ALWAYS);
            }

            @Override
            public TableView<WalkingRoute> getTable() {
                table.setRowFactory(tv -> {
                    TableRow<WalkingRoute> row = new TableRow<>();
                    row.setOnMouseClicked(event -> {
                        if (event.getClickCount() == 2 && !row.isEmpty()) {
                            WalkingRoute route = row.getItem();
                            // You still need navigation manager here - see solutions below
                            navigationManager.setScreen(new MapController());
                        }
                    });
                    return row;
                });
                return table;
            }

            @Override
            public void setData(Dao dao, FilterParameters filterParameters) {
                List<WalkingRoute> freshData = dao.getWalkingRoutes(filterParameters);
                items.setAll(freshData);
            }

            @Override
            public List<String> visibleFilters() {
                return List.of("distance", "region", "difficulty");
            }

            @Override
            public String toString() {
                return "Walks";
            }

            @Override
            public int getNumberOfRows() {
                return items.size();
            }

        };

        NavigationManager navigationManager;

        public void setNavigationManager(NavigationManager navigationManager) {
            this.navigationManager = navigationManager;
        }

        public abstract TableView<? extends MapPoint> getTable();

        public abstract void setData(Dao dao, FilterParameters filterParameters);

        public abstract List<String> visibleFilters();

        public abstract int getNumberOfRows();


    }

    @FXML
    private ChoiceBox<View> viewChoiceBox;
    @FXML
    private TextField textFilterTextField;
    @FXML
    private Button distanceFilterButton;
    @FXML
    private Button difficultyFilterButton;
    @FXML
    private Button regionFilterButton;
    @FXML
    private Button facilitiesFilterButton;
    @FXML
    private Button accessFilterButton;
    @FXML
    private Button activitiesFilterButton;

    @FXML
    private VBox tableContainerVbox;
    private TableView<?> dataTableView;

    private Map<String, Button> filterMap = new HashMap<>();


    public ExploreController() {
    }

    @FXML
    private Text rowsLoadedText;


    private void updateData() {
        FilterParameters fp = filterParametersBuilder.build();
        selectedView.setData(getDao(), fp);

        updateRowsLoadedText();
    }

    private void setTable(View view) {
        dataTableView = view.getTable();
        tableContainerVbox.getChildren().clear();
        tableContainerVbox.getChildren().add(dataTableView);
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
        viewChoiceBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                selectedView = newValue;
                setTable(newValue);
                updateFilters();
                updateData();
            }
        });

        initialiseTableAndFilters();

        initialiseTextFilter();
        initialiseDistanceRangeFilter();
        initialiseCheckListFilter(difficultyFilterButton, "Difficulty", difficulties, filterParametersBuilder::difficultiesAnyOf);
        initialiseCheckListFilter(regionFilterButton, "Region", regions, filterParametersBuilder::regionsAnyOf);
        initialiseCheckListFilter(facilitiesFilterButton, "Facilities", facilities, filterParametersBuilder::facilitiesAnyOf);
        initialiseCheckListFilter(accessFilterButton, "Access", accessByValues, filterParametersBuilder::accessByAnyOf);
        initialiseCheckListFilter(activitiesFilterButton, "Activities", activities, filterParametersBuilder::activitiesAnyOf);
    }

    private void updateRowsLoadedText() {
        rowsLoadedText.setText(selectedView.getNumberOfRows() + " rows loaded");
    }

    private void initialiseTableAndFilters() {
        filterMap.put("distance", distanceFilterButton);
        filterMap.put("difficulty", difficultyFilterButton);
        filterMap.put("region", regionFilterButton);
        filterMap.put("facilities", facilitiesFilterButton);
        filterMap.put("access", accessFilterButton);
        filterMap.put("activities", activitiesFilterButton);

        // Give the views a navigation manager to use
        View.WALKING_ROUTE.setNavigationManager(getNavigationManager());
        View.HUT.setNavigationManager(getNavigationManager());
        View.CAMPSITE.setNavigationManager(getNavigationManager());

        setTable(selectedView);
        updateFilters();
        updateData();
    }

    /**
     * initialises the text filter box with a debounce
     */
    private void initialiseTextFilter() {
        // Add debounce
        PauseTransition pause = new PauseTransition(Duration.seconds(0.5));

        textFilterTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterParametersBuilder.textQuery(newValue);
            pause.setOnFinished(event -> {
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
    private <T> void initialiseCheckListFilter(Button filterButton, String title, List<T> items, Consumer<List<T>> onApply) {

        CheckListView<T> checkListView = new CheckListView<>(FXCollections.observableList(items));
        checkListView.getCheckModel().checkAll();

        PopOver popOver = PopOverBuilder.create().withTitle("Access Filter").withWidth(200).withHeight(300).withContent(checkListView).withActionButton("Apply", event -> {
            List<T> checkedItems = checkListView.getCheckModel().getCheckedItems();
            logger.info("{}: {}", title, checkedItems);
            if (checkedItems.equals(items)) {
                onApply.accept(List.of());
            } else {
                onApply.accept(checkedItems);
                logger.info("{}: {}", title, checkedItems);
            }
            filterButton.setText(formatCheckListButtonText(title, items.stream().map(Object::toString).toList(), checkListView.getCheckModel().getCheckedItems().stream().map(Object::toString).toList()));
            updateData();
        }).build();


        filterButton.onActionProperty().set(event -> {
            Platform.runLater(() -> {
                // Put it 5px below the bottom of the button
                Bounds bounds = filterButton.localToScreen(filterButton.getBoundsInLocal());
                popOver.show(filterButton, bounds.getMinX(), bounds.getMaxY() + 5);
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

        PopOver popOver = PopOverBuilder.create().withTitle("Distance Filter").withWidth(300).withContent(popOverContentVBox).withActionButton("Apply", event -> {
            int minDistance = (int) distanceRangeSlider.getLowValue();
            int maxDistance = (int) distanceRangeSlider.getHighValue();
            filterParametersBuilder.minDistance((double) minDistance * 1000); //todo this logic should be handled instead in filterParams. should accept km.

            if (maxDistance == MAX_DISTANCE_RANGE) {
                filterParametersBuilder.maxDistance(null);
            } else {
                filterParametersBuilder.maxDistance(distanceRangeSlider.getHighValue() * 1000);//todo this logic should be handled instead in filterParams. should accept km.
            }

            distanceFilterButton.setText(formatDistanceButtonText(minDistance, maxDistance));
            logger.info("Min distance: " + minDistance + " Max distance: " + maxDistance);
            updateData();
        }).build();


        distanceFilterButton.setText(formatDistanceButtonText(0, MAX_DISTANCE_RANGE));
        distanceFilterButton.onActionProperty().set(event -> {
            Platform.runLater(() -> {
                // Put it 5px below the bottom of the button
                Bounds bounds = distanceFilterButton.localToScreen(distanceFilterButton.getBoundsInLocal());
                popOver.show(distanceFilterButton, bounds.getMinX(), bounds.getMaxY() + 5);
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
        ChangeListener<Number> distanceRangeChangeListener = (obs, oldVal, newVal) -> {
            int minDistance = (int) distanceRangeSlider.getLowValue();
            int maxDistance = (int) distanceRangeSlider.getHighValue();

            String labelText = formatDistanceLabelText(minDistance, maxDistance);

            distanceRangeLabel.setText(labelText);
        };

        distanceRangeSlider.lowValueProperty().addListener(distanceRangeChangeListener);
        distanceRangeSlider.highValueProperty().addListener(distanceRangeChangeListener);

        distanceRangeSlider.setLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(Number value) {
                int intValue = value.intValue();
                return intValue >= MAX_DISTANCE_RANGE ? String.format("%d+", MAX_DISTANCE_RANGE) : String.valueOf(intValue);
            }

            @Override
            public Number fromString(String string) {
                return String.format("%d+", MAX_DISTANCE_RANGE).equals(string) ? MAX_DISTANCE_RANGE : Integer.parseInt(string);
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
    private String formatCheckListButtonText(String title, List<String> all, List<String> selected) {
        if (selected.isEmpty()) {
            return String.format("%s: None", title);
        } else if (selected.size() == all.size()) {
            return String.format("%s: All", title);
        } else if (selected.size() == 1) {
            return String.format("%s: %s", title, selected.getFirst());
        } else if (selected.size() <= 3) {
            return String.format("%s: %s", title, String.join(", ", selected));
        } else {
            return String.format("%s: %d+ selected", title, selected.size());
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
