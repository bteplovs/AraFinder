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
import javafx.scene.text.Font;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;

import java.awt.Desktop;

// TODO: Add this controller + fxml. dont forget to accept param for walk/hut/campsite
public class DetailedViewController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(DetailedViewController.class);


    WalkingRoute route;
    URL url;
    CulturalContent culturalContent;
    Font ptUIRootFont;

    @FXML private Label nameLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label difficultyLabel;
    @FXML private Label completionTime;
    @FXML private Button addCulturalContButton;
    @FXML private Button docPageButton;
    @FXML private VBox culturalContentContainer;
    @FXML private VBox actionsContainer;


    public DetailedViewController() {
        String webpage = "https://www.doc.govt.nz/parks-and-recreation/places-to-go/central-north-island/places/tongariro-national-park/things-to-do/tracks/round-the-mountain-track/";
        try {
            URI uri = new URI("https://unsplash.com/photos/brown-dirt-road-between-green-grass-and-trees-during-daytime-H8vhhepiiaU");
            url = uri.toURL();
            Duration duration = Duration.ofHours(5);
            this.route =  new WalkingRoute(1, "Great Walk 101", "Great Walk FR Guys",
                    new Point(1.0, 1.0), webpage, url, "route", 20,
                    Difficulty.EASY, duration);
        } catch (URISyntaxException | MalformedURLException | RuntimeException e) {
            e.printStackTrace();
        }


    }

    @FXML
    public void initialize() {
        setLabels();
        setStylings();
        alterButtons();

        // ObservableList<CulturalContent> culturalContents = FXCollections.observableArrayList();
        List<CulturalContent> culturalContents = new ArrayList<CulturalContent>();
        String culturalURL = "https://www.newzealand.com/nz/maori-culture/";
        for (int i = 0; i < 10; i++) {
            CulturalContent culturalContent = new CulturalContent(
                    i, "/assets/icon.png/", "This is prestigious piece of cultural heritage", culturalURL, route
            );
            culturalContents.add(culturalContent);
        }

        for (CulturalContent culturalContent : culturalContents) {
            getDao().saveCulturalContent(route, culturalContent);
        }

        AddCulturalContentCards(culturalContents);
    }

    void setStylings() {
        actionsContainer.setStyle("-fx-border-color: black; " +
                "-fx-border-width: 1; " +
                "-fx-border-style: solid; " +
                "-fx-border-radius: 5; " +
                "-fx-border-insets: 5;" +
                "-fx-background-color: #d7d9d8;" +
                "-fx-background-radius: 10;");
        try {
            InputStream fontStream = getClass().getResourceAsStream("/fonts/pt-root-ui.light.ttf");
            this.ptUIRootFont = Font.loadFont(fontStream, 14);
        } catch ( InputMismatchException e ) {
            e.printStackTrace();
        }
        descriptionLabel.setFont(ptUIRootFont);
        difficultyLabel.setFont(ptUIRootFont);
        completionTime.setFont(ptUIRootFont);
        addCulturalContButton.setFont(ptUIRootFont);
        docPageButton.setFont(ptUIRootFont);

    }

    void setLabels() {
        nameLabel.setText(route.getName());
        descriptionLabel.setText(route.getDescription());
        String formattedDifficulty = Character.toTitleCase(route.getDifficulty().toString().charAt(0))
                + route.getDifficulty().toString().substring(1).toLowerCase();
        difficultyLabel.setText("Difficulty: " + formattedDifficulty);
        completionTime.setText("Completion Time: " + route.getCompletionTime().toHours() + "hrs");
    }

    void alterButtons() {
        if (route.getWebpage() != null) {
            docPageButton.setVisible(true);
            docPageButton.setDisable(false);
        } else {
            docPageButton.setVisible(false);
            docPageButton.setDisable(true);
        }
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

    @FXML
    void goDocPage() {
        try {
            URI website = new URI(route.getWebpage());
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop desktop = Desktop.getDesktop();
                desktop.browse(website);
            }
        } catch (URISyntaxException | IOException e) {
            e.printStackTrace();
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

