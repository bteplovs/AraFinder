package ui;

import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.StringConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.PopOver;
import org.controlsfx.control.RangeSlider;
import org.jetbrains.annotations.NotNull;
import ui.utils.PopOverBuilder;

import java.util.List;

public class ExploreController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(ExploreController.class);

    @FXML
    private TextField searchBar;


    @FXML
    private Button testFilterButton;

    @FXML
    private ChoiceBox<String> sortByChoiceBox;


    private static final int MAX_LENGTH_RANGE = 20;

    public ExploreController() {
    }


    @FXML
    private void initialize() {
        sortByChoiceBox.setItems(
                FXCollections.observableList(List.of("Length (Low to High)", "Length (High to Low)", "Name (A-Z)", "Name (Z-A)"))
        );
        sortByChoiceBox.getSelectionModel().selectFirst();

        initializeRangeSliderButton();

    }


    private void initializeRangeSliderButton() {
        VBox popOverContentVBox = getPopOverContentVBox();

        PopOver popOver = PopOverBuilder.create()
                .withTitle("Distance Filter")
                .withDescription("Range distance Filter; chose the min and max range.")
                .withWidth(300)
                .withContent(popOverContentVBox)
                .withActionButton("Apply", event -> {
                    logger.info("Applying filter");
                })
                .build();

        popOver.setArrowIndent(40);
        popOver.setDetachable(false);
        popOver.setFadeInDuration(Duration.seconds(0.3));
        popOver.setFadeInDuration(Duration.seconds(0.3));

        testFilterButton.onActionProperty().set(event -> {
            popOver.show(testFilterButton);
        });
    }

    private @NotNull VBox getPopOverContentVBox() {
        Label distanceRangeLabel = new Label(String.format("Between 0 and %d+ km", MAX_LENGTH_RANGE));

        RangeSlider distanceRangeSlider = new RangeSlider();
        distanceRangeSlider.setShowTickLabels(true);
        distanceRangeSlider.setShowTickMarks(true);
        distanceRangeSlider.setSnapToTicks(true);

        distanceRangeSlider.setMajorTickUnit(3.0);
        distanceRangeSlider.setMinorTickCount(2);
        distanceRangeSlider.setBlockIncrement(1.0);

        // Set min max
        distanceRangeSlider.setMin(0);
        distanceRangeSlider.setMax(MAX_LENGTH_RANGE);

        // Set initial values
        distanceRangeSlider.setLowValue(0);
        distanceRangeSlider.setHighValue(MAX_LENGTH_RANGE);


        // change listener
        ChangeListener<Number> distanceRangeChangeListener = (obs, oldVal, newVal) -> {
            int minLength = (int) distanceRangeSlider.getLowValue();
            int maxLength = (int) distanceRangeSlider.getHighValue();

            if (maxLength ==MAX_LENGTH_RANGE) {
                distanceRangeLabel.setText(String.format("Between %d and %d+ km", minLength,MAX_LENGTH_RANGE));
            } else {
                distanceRangeLabel.setText(String.format("Between %d and %d km", minLength, maxLength));
            }
        };

        distanceRangeSlider.lowValueProperty().addListener(distanceRangeChangeListener);
        distanceRangeSlider.highValueProperty().addListener(distanceRangeChangeListener);

        distanceRangeSlider.setLabelFormatter(new StringConverter<Number>() {
            @Override
            public String toString(Number value) {
                int intValue = value.intValue();
                return intValue >= MAX_LENGTH_RANGE ? String.format("%d+",MAX_LENGTH_RANGE) : String.valueOf(intValue);
            }

            @Override
            public Number fromString(String string) {
                return String.format("%d+",MAX_LENGTH_RANGE).equals(string) ? MAX_LENGTH_RANGE : Integer.parseInt(string);
            }
        });

        // popup content Vbox
        VBox popOverContentVBox = new VBox();
        popOverContentVBox.setSpacing(10);
        popOverContentVBox.getChildren().addAll(distanceRangeLabel, distanceRangeSlider);

        return popOverContentVBox;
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
