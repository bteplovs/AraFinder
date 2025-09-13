package ui;


import data.*;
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
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.Duration;
import java.util.List;

// TODO: Add this controller + fxml. dont forget to accept param for walk/hut/campsite
public class DetailedViewController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(DetailedViewController.class);


    WalkingRoute route;
    URL url;
    CulturalContent culturalContent;

    @FXML private Label nameLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label difficultyLabel;
    @FXML private Label completionTime;
    @FXML private Button addCulturalContButton;
    @FXML private Button docPageButton;
    @FXML private VBox culturalContentContainer;
    @FXML private VBox actionsContainer;

    public DetailedViewController() {
        try {
            URI uri = new URI("https://unsplash.com/photos/brown-dirt-road-between-green-grass-and-trees-during-daytime-H8vhhepiiaU");
            url = uri.toURL();
            Duration duration = Duration.ofHours(5);
            this.route =  new WalkingRoute(1, "Great Walk 101", "Great Walk FR Guys",
                    new Point(1.0, 1.0), "Webpage", url, "route", 20,
                    Difficulty.EASY, duration);
        } catch (URISyntaxException | MalformedURLException | RuntimeException e) {
            e.printStackTrace();
        }


    }

    @FXML
    public void initialize() {
        setLabels();
        setStylings();

        ObservableList<CulturalContent> culturalContents = FXCollections.observableArrayList();
        for (int i = 0; i < 10; i++) {
            CulturalContent culturalContent = new CulturalContent(
                    i, "/assets/icon.png/", "This is prestigious piece of cultural heritage", "Something random idk", route
            );
            culturalContents.add(culturalContent);
        }


        for (CulturalContent culturalContent : culturalContents) {
            getDao().saveCulturalContent(route, culturalContent);
        }

        System.out.println(getDao().getAllCulturalContent().size());
        AddCulturalContentCards(getDao().getAllCulturalContent());

    }

    void setStylings() {
        actionsContainer.setStyle("-fx-border-color: black; " +
                "-fx-border-width: 1; " +
                "-fx-border-style: solid; " +
                "-fx-border-radius: 5; " +
                "-fx-border-insets: 5;" +
                "-fx-background-color: #d7d9d8;");
    }

    void setLabels() {
        nameLabel.setText(route.getName());
        descriptionLabel.setText(route.getDescription());
        difficultyLabel.setText("Difficulty: " + route.getDifficulty());
        completionTime.setText("Completion Time: " + route.getCompletionTime().toHours());
    }

    void AddCulturalContentCards(List<CulturalContent> culturalContents) {
        culturalContentContainer.getChildren().clear();

        for (CulturalContent culturalContent : culturalContents) {
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/culturalContentCards.fxml"));
                GridPane culturalCard = (GridPane) fxmlLoader.load();
                CulturalCardController controller = fxmlLoader.getController();
                controller.setCulturalContent(culturalContent);
                controller.setSceneDetails();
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

