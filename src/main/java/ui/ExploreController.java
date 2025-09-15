package ui;

import data.Difficulty;
import filter.FilterParameters;
import filter.FilterParametersBuilder;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.CheckListView;
import org.controlsfx.control.PopOver;
import org.controlsfx.control.RangeSlider;
import org.jetbrains.annotations.NotNull;
import ui.utils.PopOverBuilder;

import java.util.List;

public class ExploreController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(ExploreController.class);

    private final FilterParametersBuilder filterParametersBuilder = new FilterParametersBuilder();
    private final List<Difficulty> difficulties = List.of(Difficulty.values());
    private final List<String> facilities = List.of("fire-pit", "toilet", "shower");
    private final List<String> regions = List.of("west coast", "canterbury");
    private final List<String> accessByValues = List.of("Campervan", "Car", "Caravan");
    private final List<String> activities = List.of("Fishing", "Swimming");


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

    private static final int MAX_DISTANCE_RANGE = 20;

    public ExploreController() {
    }


    @FXML
    private void initialize() {
        initialiseDistanceRangeFilter();
        initialiseDifficultyFilter();
        initialiseRegionFilter();
        initialiseFacilitiesFilter();
        initialiseAccessFilter();
        initialiseActivitiesFilter();
    }


    private void updateData() {

        FilterParameters fp = filterParametersBuilder.build();


    }

    public void initialiseActivitiesFilter() {
        CheckListView<String> popoverContentCheckListView = new CheckListView<>(FXCollections.observableList(activities));
        popoverContentCheckListView.getCheckModel().checkAll();

        PopOver popOver = PopOverBuilder.create()
                .withTitle("Access Filter")
                .withWidth(175)
                .withHeight(200)
                .withContent(popoverContentCheckListView)
                .withActionButton("Apply", event -> {
                    filterParametersBuilder.facilitiesAnyOf(popoverContentCheckListView.getCheckModel().getCheckedItems());
                    logger.info(popoverContentCheckListView.getCheckModel().getCheckedItems());
                    activitiesFilterButton.setText(formatCheckListButtonText("Access", activities, popoverContentCheckListView.getCheckModel().getCheckedItems()));
                    updateData();
                })
                .build();


        activitiesFilterButton.onActionProperty().set(event -> {
            Platform.runLater(
                    () -> {
                        // Put it 5px below the bottom of the button
                        Bounds bounds = activitiesFilterButton.localToScreen(activitiesFilterButton.getBoundsInLocal());
                        popOver.show(activitiesFilterButton, bounds.getMinX(), bounds.getMaxY() + 5);
                    }
            );
        });
    }

    public void initialiseAccessFilter() {
        CheckListView<String> popoverContentCheckListView = new CheckListView<>(FXCollections.observableList(accessByValues));
        popoverContentCheckListView.getCheckModel().checkAll();

        PopOver popOver = PopOverBuilder.create()
                .withTitle("Access Filter")
                .withWidth(175)
                .withHeight(200)
                .withContent(popoverContentCheckListView)
                .withActionButton("Apply", event -> {
                    filterParametersBuilder.facilitiesAnyOf(popoverContentCheckListView.getCheckModel().getCheckedItems());
                    logger.info(popoverContentCheckListView.getCheckModel().getCheckedItems());
                    accessFilterButton.setText(formatCheckListButtonText("Access", accessByValues, popoverContentCheckListView.getCheckModel().getCheckedItems()));
                    updateData();
                })
                .build();


        accessFilterButton.onActionProperty().set(event -> {
            Platform.runLater(
                    () -> {
                        // Put it 5px below the bottom of the button
                        Bounds bounds = accessFilterButton.localToScreen(accessFilterButton.getBoundsInLocal());
                        popOver.show(accessFilterButton, bounds.getMinX(), bounds.getMaxY() + 5);
                    }
            );
        });
    }

    public void initialiseFacilitiesFilter() {
        CheckListView<String> popoverContentCheckListView = new CheckListView<>(FXCollections.observableList(facilities));
        popoverContentCheckListView.getCheckModel().checkAll();

        PopOver popOver = PopOverBuilder.create()
                .withTitle("Facilities Filter")
                .withWidth(175)
                .withHeight(200)
                .withContent(popoverContentCheckListView)
                .withActionButton("Apply", event -> {
                    filterParametersBuilder.facilitiesAnyOf(popoverContentCheckListView.getCheckModel().getCheckedItems());
                    logger.info(popoverContentCheckListView.getCheckModel().getCheckedItems());
                    facilitiesFilterButton.setText(formatCheckListButtonText("Facilities", facilities, popoverContentCheckListView.getCheckModel().getCheckedItems()));
                    updateData();
                })
                .build();


        facilitiesFilterButton.onActionProperty().set(event -> {
            Platform.runLater(
                    () -> {
                        // Put it 5px below the bottom of the button
                        Bounds bounds = facilitiesFilterButton.localToScreen(facilitiesFilterButton.getBoundsInLocal());
                        popOver.show(facilitiesFilterButton, bounds.getMinX(), bounds.getMaxY() + 5);
                    }
            );
        });
    }

    public void initialiseRegionFilter() {
        CheckListView<String> popoverContentCheckListView = new CheckListView<>(FXCollections.observableList(regions));
        popoverContentCheckListView.getCheckModel().checkAll();

        PopOver popOver = PopOverBuilder.create()
                .withTitle("Difficulty Filter")
                .withWidth(175)
                .withHeight(200)
                .withContent(popoverContentCheckListView)
                .withActionButton("Apply", event -> {
                    filterParametersBuilder.regionsAnyOf(popoverContentCheckListView.getCheckModel().getCheckedItems());
                    logger.info(popoverContentCheckListView.getCheckModel().getCheckedItems());
                    regionFilterButton.setText(formatCheckListButtonText("Region", regions, popoverContentCheckListView.getCheckModel().getCheckedItems()));
                    updateData();
                })
                .build();


        regionFilterButton.onActionProperty().set(event -> {
            Platform.runLater(
                    () -> {
                        // Put it 5px below the bottom of the button
                        Bounds bounds = regionFilterButton.localToScreen(regionFilterButton.getBoundsInLocal());
                        popOver.show(regionFilterButton, bounds.getMinX(), bounds.getMaxY() + 5);
                    }
            );
        });

    }

    /**
     * Initializes the difficulty filter combo box with predefined difficulty levels.
     */
    private void initialiseDifficultyFilter() {

        CheckListView<Difficulty> popoverContentCheckListView = new CheckListView<>(FXCollections.observableArrayList(difficulties));
        popoverContentCheckListView.getCheckModel().checkAll();

        popoverContentCheckListView.setCellFactory(lv -> new CheckBoxListCell<>(popoverContentCheckListView::getItemBooleanProperty) {
            @Override
            public void updateItem(Difficulty item, boolean empty) {
                super.updateItem(item, empty);
                if (item != null && !empty) {
                    setText(item.displayName());
                }
            }
        });
        popoverContentCheckListView.setFixedCellSize(24); // 24px is a good default row height
        popoverContentCheckListView.prefHeightProperty().bind(
                Bindings.size(popoverContentCheckListView.getItems())
                        .multiply(popoverContentCheckListView.getFixedCellSize())
                        .add(2) // small padding so borders don't clip
        );

        PopOver popOver = PopOverBuilder.create()
                .withTitle("Difficulty Filter")
                .withWidth(175)
                .withContent(popoverContentCheckListView)
                .withActionButton("Apply", event -> {
                    filterParametersBuilder.difficultiesAnyOf(popoverContentCheckListView.getCheckModel().getCheckedItems());
                    logger.info(popoverContentCheckListView.getCheckModel().getCheckedItems());
                    difficultyFilterButton.setText(formatCheckListButtonText(
                            "Difficulty",
                            difficulties.stream().map(Difficulty::displayName).toList(),
                            popoverContentCheckListView.getCheckModel().getCheckedItems().stream().map(Difficulty::displayName).toList()
                    ));
                    updateData();
                })
                .build();

        difficultyFilterButton.onActionProperty().set(event -> {
            Platform.runLater(
                    () -> {
                        // Put it 5px below the bottom of the button
                        Bounds bounds = difficultyFilterButton.localToScreen(difficultyFilterButton.getBoundsInLocal());
                        popOver.show(difficultyFilterButton, bounds.getMinX(), bounds.getMaxY() + 5);
                    }
            );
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

        PopOver popOver = PopOverBuilder.create()
                .withTitle("Distance Filter")
                .withWidth(300)
                .withContent(popOverContentVBox)
                .withActionButton("Apply", event -> {
                    int minDistance = (int) distanceRangeSlider.getLowValue();
                    int maxDistance = (int) distanceRangeSlider.getHighValue();
                    filterParametersBuilder.minDistance((double) minDistance);

                    if (maxDistance == MAX_DISTANCE_RANGE) {
                        filterParametersBuilder.maxDistance(null);
                    } else {
                        filterParametersBuilder.maxDistance(distanceRangeSlider.getHighValue());
                    }

                    distanceFilterButton.setText(formatDistanceButtonText(minDistance, maxDistance));
                    logger.info("Min distance: " + minDistance + " Max distance: " + maxDistance);
                    updateData();
                })
                .build();


        distanceFilterButton.setText(formatDistanceButtonText(0, MAX_DISTANCE_RANGE));
        distanceFilterButton.onActionProperty().set(event -> {
            Platform.runLater(
                    () -> {
                        // Put it 5px below the bottom of the button
                        Bounds bounds = distanceFilterButton.localToScreen(distanceFilterButton.getBoundsInLocal());
                        popOver.show(distanceFilterButton, bounds.getMinX(), bounds.getMaxY() + 5);
                    }
            );
        });
    }

    /**
     * Creates and configures the content for the distance filter popup.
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
        } else {
            return String.format("%s: %s", title, String.join(", ", selected));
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
