package ui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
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
    private Button testFilterButton;

    @FXML
    private ChoiceBox<String> sortByChoiceBox;


    private static final int MAX_LENGTH_RANGE = 15;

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

    private void setLengthRangeLabel() {

    }



    private void initializeRangeSliderButton() {

        HBox distanceTextField = new HBox();

        TextField minDistanceTextField = new TextField();
        HBox.setHgrow(minDistanceTextField, Priority.ALWAYS);
        TextField maxDistanceTextField = new TextField();
        HBox.setHgrow(maxDistanceTextField, Priority.ALWAYS);

        distanceTextField.getChildren().addAll(minDistanceTextField, maxDistanceTextField);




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
        distanceRangeSlider.setLowValue(5);
        distanceRangeSlider.setHighValue(MAX_LENGTH_RANGE);


        distanceRangeSlider.lowValueProperty().addListener((observable, oldValue, newValue) -> {
            int minLength = (int) distanceRangeSlider.getLowValue();
            int maxLength = (int) distanceRangeSlider.getHighValue();

            if (maxLength ==MAX_LENGTH_RANGE) {
                testFilterButton.setText(String.format("Distance: Between %d km and %d+ km", minLength,MAX_LENGTH_RANGE));
            } else {
                testFilterButton.setText(String.format("Distance: Between %d km and %d km", minLength, maxLength));
            }

        });

        distanceRangeSlider.highValueProperty().addListener((observable, oldValue, newValue) -> {
            int minLength = (int) distanceRangeSlider.getLowValue();
            int maxLength = (int) distanceRangeSlider.getHighValue();

            if (maxLength ==MAX_LENGTH_RANGE) {
                testFilterButton.setText(String.format("Distance: Between %d km and %d+ km", minLength,MAX_LENGTH_RANGE));
            } else {
                testFilterButton.setText(String.format("Distance: Between %d km and %d km", minLength, maxLength));

            }
        });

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

        // Header
        VBox popupHeader = new VBox();
        Label popupTitle = new Label("Distance");
        Label popupDescription = new Label("Distance filter by range. ");
        popupHeader.getChildren().addAll(popupTitle,popupDescription);


        // Footer
        HBox popUpFooter = new HBox();

        popUpFooter.getChildren().add(new Button("Apply"));
        popUpFooter.setAlignment(Pos.BOTTOM_RIGHT);
        VBox.setVgrow(popUpFooter, Priority.ALWAYS);



        // popup content
        VBox popUpContentVBox = new VBox();

        popUpContentVBox.setPrefWidth(300);
        popUpContentVBox.setPadding(new Insets(10));
        popUpContentVBox.setSpacing(10);

        popUpContentVBox.getChildren().addAll(popupHeader, distanceTextField,distanceRangeSlider, popUpFooter);



        PopOver popOver = new PopOver(popUpContentVBox);
        popOver.setArrowLocation(PopOver.ArrowLocation.TOP_LEFT);
        popOver.setArrowSize(0);
        popOver.setDetachable(false);
        popOver.setFadeInDuration(Duration.seconds(0.3));
        popOver.setFadeInDuration(Duration.seconds(0.3));

        testFilterButton.onActionProperty().set(event -> {
            popOver.show(testFilterButton);
        });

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
