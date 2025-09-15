package ui;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.StringConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.CheckComboBox;
import org.controlsfx.control.CheckListView;
import org.controlsfx.control.PopOver;
import org.controlsfx.control.RangeSlider;
import org.jetbrains.annotations.NotNull;
import ui.utils.PopOverBuilder;

import java.util.List;

public class ExploreController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(ExploreController.class);

    @FXML
    private ChoiceBox<String> sortByChoiceBox;

    // Filters FXML
    @FXML
    private TextField textFilterTextField;

    @FXML
    private Button difficultyFilterButton;

    @FXML
    private CheckComboBox<String> regionsFilterCheckComboBox;

    @FXML
    private CheckComboBox<String> facilitiesFilterCheckComboBox;

    @FXML
    private CheckComboBox<String> accessFilterCheckComboBox;

    @FXML
    private Button distanceFilterButton;


    private static final int MAX_DISTANCE_RANGE = 20;

    public ExploreController() {
    }


    @FXML
    private void initialize() {
        sortByChoiceBox.setItems(
                FXCollections.observableList(List.of("Length (Low to High)", "Length (High to Low)", "Name (A-Z)", "Name (Z-A)"))
        );
        sortByChoiceBox.getSelectionModel().selectFirst();

        initializeRangeSliderButton();
        initializeTextFilter();
        initializeDifficultyFilter();
        initializeRegionsFilter();
        initializeFacilitiesFilter();
        initializeAccessFilter();
    }


    /**
     * Initializes the text filter text box.
     */
    private void initializeTextFilter() {
        // Todo: Add Change listener (should have debounce or apply button)
    }


    /**
     * Initializes the regions filter combo box with predefined difficulty levels.
     */
    private void initializeRegionsFilter() {
        // Todo: Add values and Change listener (should have debounce or apply button)
        regionsFilterCheckComboBox.setTitle("Regions: Any");
    }


    /**
     * Initializes the facilities filter combo box with predefined difficulty levels.
     */
    private void initializeFacilitiesFilter() {
        // Todo: Add values and  Change listener (should have debounce or apply button)
        facilitiesFilterCheckComboBox.setTitle("Facilities: Any");
    }

    /**
     * Initializes the access filter combo box with predefined difficulty levels.
     */
    private void initializeAccessFilter() {
        // Todo: Add values and Change listener (should have debounce or apply button)
        accessFilterCheckComboBox.setTitle("Access: Any");
    }


    /**
     * Initializes the difficulty filter combo box with predefined difficulty levels.
     */
    private void initializeDifficultyFilter() {

        // Todo: use enum
        CheckListView<String> popoverContentCheckListView = new CheckListView<>(FXCollections.observableArrayList("Easiest", "Easy", "Medium", "Hard"));
        popoverContentCheckListView.getCheckModel().checkAll();
        popoverContentCheckListView.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {
            difficultyFilterButton.setText(formatDifficultyCheckComboBoxText(popoverContentCheckListView.getCheckModel().getCheckedItems()));
        });

        PopOver popOver = PopOverBuilder.create()
                .withTitle("Distance Filter")
                .withWidth(150)
                .withHeight(200)
                .withContent(popoverContentCheckListView)
                .withActionButton("Apply", event -> {
                    logger.info("Applying filter");
                })
                .build();

        popOver.setArrowIndent(0);
        popOver.setDetachable(false);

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
    private void initializeRangeSliderButton() {
        VBox popOverContentVBox = getRangeSliderPopOverContentVBox();

        PopOver popOver = PopOverBuilder.create()
                .withTitle("Distance Filter")
                .withWidth(300)
                .withContent(popOverContentVBox)
                .withActionButton("Apply", event -> {
                    logger.info("Applying filter");
                })
                .build();

        popOver.setArrowIndent(0);
        popOver.setDetachable(false);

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
    private @NotNull VBox getRangeSliderPopOverContentVBox() {
        Label distanceRangeLabel = new Label();
        distanceRangeLabel.setText(formatDistanceLabelText(0, MAX_DISTANCE_RANGE));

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
            String buttonText = formatDistanceButtonText(minDistance, maxDistance);

            distanceRangeLabel.setText(labelText);
            distanceFilterButton.setText(buttonText);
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

        // popup content Vbox
        VBox popOverContentVBox = new VBox();
        popOverContentVBox.setSpacing(10);
        popOverContentVBox.getChildren().addAll(distanceRangeLabel, distanceRangeSlider);

        return popOverContentVBox;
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
    private String formatDifficultyCheckComboBoxText(ObservableList<String> selected) {
        if (selected.isEmpty()) {
            return "Difficulty: None";
        } else if (selected.size() == 3) {
            return "Difficulty: All";
        } else if (selected.size() == 1) {
            return "Difficulty: " + selected.getFirst();
        } else {
            return "Difficulty: " + String.join(", ", selected);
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
