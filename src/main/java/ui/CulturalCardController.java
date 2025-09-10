package ui;

import javafx.fxml.FXML;
import javafx.scene.layout.GridPane;

public class CulturalCardController extends ScreenController {

    @FXML
    GridPane culturalContentPane;

    @FXML
    void initialize() {
        culturalContentPane.setStyle("-fx-border-color: black; " +
                "-fx-border-width: 0.5; " +
                "-fx-border-style: solid; " +
                "-fx-border-radius: 3; " +
                "-fx-border-insets: 3;");
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/moreDetails.fxml";
    }

    @Override
    public String getTitle() {
        return "Cultural Content";
    }

    @Override
    public Screen getScreenId() {
        return Screen.CULTURAL_CARD;
    }
}
