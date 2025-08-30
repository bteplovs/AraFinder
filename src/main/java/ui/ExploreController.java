package ui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.PopOver;
import org.controlsfx.control.RangeSlider;

import java.nio.file.Path;
import java.util.List;

public class ExploreController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(ExploreController.class);

    @FXML
    private TextField searchBar;

    @FXML
    private VBox dataScrollPane;

    @FXML
    private SplitPane mainContentSplitPane;

    @FXML
    private VBox filterVBox;

    @FXML
    private Button testFilterButton;

    @FXML
    private ChoiceBox<String> sortByChoiceBox;

    @FXML
    private Label lengthRangeLabel;

    @FXML
    private Button toggleFilterButton;


    private static final int MAX_LENGTH_RANGE = 15;

    public ExploreController() {
    }


    @FXML
    private void initialize() {
        sortByChoiceBox.setItems(
                FXCollections.observableList(List.of("Length (Low to High)", "Length (High to Low)", "Name (A-Z)", "Name (Z-A)"))
        );
        sortByChoiceBox.getSelectionModel().selectFirst();


        toggleFilterButton.setOnAction(event -> {
            if (mainContentSplitPane.getItems().contains(filterVBox)) {
                mainContentSplitPane.getItems().remove(filterVBox);
            } else {
                mainContentSplitPane.getItems().add(filterVBox);
                mainContentSplitPane.setDividerPosition(0,0.8);
            }
        });

        initializeRangeSlider();


        Label lengthRangeLabel = new Label();
        RangeSlider lengthRangeSlider = new RangeSlider();
        lengthRangeSlider.setShowTickLabels(true);
        lengthRangeSlider.setShowTickMarks(true);
        lengthRangeSlider.setSnapToTicks(true);

        lengthRangeSlider.setMajorTickUnit(3.0);
        lengthRangeSlider.setMinorTickCount(2);
        lengthRangeSlider.setBlockIncrement(1.0);

        // Set min max
        lengthRangeSlider.setMin(0);
        lengthRangeSlider.setMax(MAX_LENGTH_RANGE);

        // Set initial values
        lengthRangeSlider.setLowValue(5);
        lengthRangeSlider.setHighValue(MAX_LENGTH_RANGE);


        lengthRangeSlider.lowValueProperty().addListener((observable, oldValue, newValue) -> {
            int minLength = (int) lengthRangeSlider.getLowValue();
            int maxLength = (int) lengthRangeSlider.getHighValue();

            if (maxLength ==MAX_LENGTH_RANGE) {
                lengthRangeLabel.setText(String.format("Between %d km and %d+ km", minLength,MAX_LENGTH_RANGE));
                testFilterButton.setText(String.format("Distance: Between %d km and %d+ km", minLength,MAX_LENGTH_RANGE));
            } else {
                lengthRangeLabel.setText(String.format("Between %d km and %d km", minLength, maxLength));
                testFilterButton.setText(String.format("Distance: Between %d km and %d km", minLength, maxLength));
            }

        });

        lengthRangeSlider.highValueProperty().addListener((observable, oldValue, newValue) -> {
            int minLength = (int) lengthRangeSlider.getLowValue();
            int maxLength = (int) lengthRangeSlider.getHighValue();

            if (maxLength ==MAX_LENGTH_RANGE) {
                lengthRangeLabel.setText(String.format("Between %d km and %d+ km", minLength,MAX_LENGTH_RANGE));
                testFilterButton.setText(String.format("Distance: Between %d km and %d+ km", minLength,MAX_LENGTH_RANGE));
            } else {
                lengthRangeLabel.setText(String.format("Between %d km and %d km", minLength, maxLength));
                testFilterButton.setText(String.format("Distance: Between %d km and %d km", minLength, maxLength));

            }
        });

        lengthRangeSlider.setLabelFormatter(new StringConverter<Number>() {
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



        VBox vBox = new VBox();
        vBox.setPrefWidth(300);
        vBox.setPrefHeight(100);
        vBox.setPadding(new Insets(10));

        HBox hBox = new HBox();

        vBox.getChildren().addAll(lengthRangeLabel, lengthRangeSlider);

        PopOver popOver = new PopOver(vBox);
        popOver.setArrowLocation(PopOver.ArrowLocation.TOP_CENTER);
        popOver.setArrowSize(5);

        testFilterButton.onActionProperty().set(event -> {
            popOver.show(testFilterButton);
        });

    }

    private void setLengthRangeLabel() {

    }



    private void initializeRangeSlider() {
        setLengthRangeLabel();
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
