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



        Label distanceRangeLabel = new Label("Between 5 and 15+ km");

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
                distanceRangeLabel.setText(String.format("Between %d and %d+ km", minLength,MAX_LENGTH_RANGE));
            } else {
                distanceRangeLabel.setText(String.format("Between %d and %d km", minLength, maxLength));
            }
        });

        distanceRangeSlider.highValueProperty().addListener((observable, oldValue, newValue) -> {
            int minLength = (int) distanceRangeSlider.getLowValue();
            int maxLength = (int) distanceRangeSlider.getHighValue();

            if (maxLength ==MAX_LENGTH_RANGE) {
                distanceRangeLabel.setText(String.format("Between %d and %d+ km", minLength,MAX_LENGTH_RANGE));
            } else {
                distanceRangeLabel.setText(String.format("Between %d and %d km", minLength, maxLength));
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
        VBox popOverHeader = new VBox();
        Label popOverTitle = new Label("Distance");
        Label popOverDescription = new Label("Distance filter by range. ");
        popOverHeader.getChildren().addAll(popOverTitle,popOverDescription);


        // Footer
        HBox popOverFooter = new HBox();

        Button popOverFooterCancelButton = new Button("Cancel");
        Button popOverFooterApplyButton = new Button("Apply");

        Pane popUpFooterSpacer = new Pane();
        HBox.setHgrow(popUpFooterSpacer, Priority.ALWAYS);

        popOverFooter.getChildren().addAll(popOverFooterCancelButton,popUpFooterSpacer,popOverFooterApplyButton);
        popOverFooter.setAlignment(Pos.BOTTOM_CENTER);
        VBox.setVgrow(popOverFooter, Priority.ALWAYS);


        // popup content
        VBox popOverContentVBox = new VBox();

        popOverContentVBox.setPrefWidth(300);
        popOverContentVBox.setPadding(new Insets(10));
        popOverContentVBox.setSpacing(10);

        popOverContentVBox.getChildren().addAll(popOverHeader, distanceRangeLabel,distanceRangeSlider, popOverFooter);



        PopOver popOver = new PopOver(popOverContentVBox);
        popOver.setArrowLocation(PopOver.ArrowLocation.TOP_LEFT);
        popOver.setArrowSize(0);
        popOver.setDetachable(false);
        popOver.setFadeInDuration(Duration.seconds(0.3));
        popOver.setFadeInDuration(Duration.seconds(0.3));

        popOverFooterCancelButton.setOnAction(event -> {popOver.hide();});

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
