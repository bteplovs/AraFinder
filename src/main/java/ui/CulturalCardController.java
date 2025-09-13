package ui;

import data.CulturalContent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;

public class CulturalCardController extends ScreenController {

    CulturalContent culturalContent;

    @FXML GridPane culturalContentPane;
    @FXML Label textWall;
    @FXML ImageView imageView;


    public CulturalCardController() {
    }

    @FXML
    void initialize() {
    }

    @FXML
    void setCulturalContent(CulturalContent culturalContent) {
        this.culturalContent = culturalContent;
    }

    @FXML
    void setSceneDetails() {
        textWall.setText(culturalContent.getInfo());
        culturalContentPane.setStyle("-fx-border-color: black; " +
                "-fx-border-width: 0.5; " +
                "-fx-border-style: solid; " +
                "-fx-border-radius: 3; " +
                "-fx-border-insets: 3;");
        Image image = new Image(culturalContent.getImage());
        imageView.setImage(image);
    }



    @Override
    public String getFxmlFile() {
        return "/fxml/culturalContentCards.fxml";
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
