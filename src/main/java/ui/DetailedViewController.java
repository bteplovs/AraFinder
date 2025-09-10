package ui;


import data.CulturalContent;
import data.WalkingRoute;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

// TODO: Add this controller + fxml. dont forget to accept param for walk/hut/campsite
public class DetailedViewController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(DetailedViewController.class);

    WalkingRoute route = new WalkingRoute(23, "Great Walk 101", "Really lovely walk fr guys", "easy", "15-20 minutes");;
    CulturalContent culturalContent;

    @FXML private Label nameLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label difficultyLabel;
    @FXML private Label completionTime;
    @FXML private Button addCulturalContButton;
    @FXML private Button docPageButton;
    @FXML private VBox culturalContentContainer;
    @FXML private VBox actionsContainer;


    @FXML
    public void initialize() {
        logger.info("DetailedViewController.initialize(): nameLabel = " + nameLabel);
        setLabels();
        actionsContainer.setStyle("-fx-border-color: black; " +
                "-fx-border-width: 1; " +
                "-fx-border-style: solid; " +
                "-fx-border-radius: 5; " +
                "-fx-border-insets: 5;" +
                "-fx-background-color: #d7d9d8;");
        ObservableList<CulturalContent> culturalContents = FXCollections.observableArrayList();
        AddCulturalContentCards();
        //culturalContentContainer.getChildren().add(new Label("Cultural Content 1"));
        // culturalContentContainer.getChildren().add(new Label("Cultural Content 2"));



    }

    void setLabels() {
        nameLabel.setText(route.getName());
        descriptionLabel.setText(route.getDescription());
        difficultyLabel.setText("Difficulty: " + route.getDifficulty());
        completionTime.setText("Completion Time: " + route.getCompletionTime());
    }

    void AddCulturalContentCards() {
        for (int i = 0; i < 4; i++) {
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/culturalContentCards.fxml"));
                GridPane culturalCard = (GridPane) fxmlLoader.load();
                culturalContentContainer.getChildren().add(culturalCard);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/moreDetails.fxml";
    }

    @Override
    public String getTitle() {
        return "Detailed View";
    }

    @Override
    public Screen getScreenId() {
        return Screen.DETAILED;
    }
}

