package ui;


import data.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;

import java.awt.Desktop;

// TODO: Add this controller + fxml. dont forget to accept param for walk/hut/campsite
public class DetailedViewController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(DetailedViewController.class);


    WalkingRoute route;
    CulturalContent culturalContent;
    Font ptUIRootFont;

    @FXML private Label nameLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label difficultyLabel;
    @FXML private Label completionTime;
    @FXML private Button addCulturalContButton;
    @FXML private Button docPageButton;
    @FXML private Button refreshButton;
    @FXML private VBox culturalContentContainer;
    @FXML private VBox actionsContainer;


    public DetailedViewController(WalkingRoute route) {
        this.route = route;
    }

    @FXML
    public void initialize() {
        setLabels();
        setStylings();
        alterButtons();

        String culturalURL = "https://www.newzealand.com/nz/maori-culture/";

        AddCulturalContentCards();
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
        refreshButton.setFont(ptUIRootFont);

    }

    void setLabels() {
        nameLabel.setText(route.getName());
        descriptionLabel.setText(route.getDescription());
        String formattedDifficulty = Character.toTitleCase(route.getDifficulty().toString().charAt(0))
                + route.getDifficulty().toString().substring(1).toLowerCase();
        difficultyLabel.setText("Difficulty: " + formattedDifficulty);
        completionTime.setText("Completion Time: " + route.getCompletionTime().toHours() + "hrs");
    }


    Boolean validateURL(String url) {
        try {
            URI uri = new URI(url);
            URL contenturl = uri.toURL();
            return true;
        } catch (java.net.MalformedURLException | java.net.URISyntaxException | java.lang.IllegalArgumentException e) {
            return false;
        }
    }

    void alterButtons() {
        if (route.getWebpage() != null && validateURL(route.getWebpage())) {
            docPageButton.setVisible(true);
            docPageButton.setDisable(false);
        } else {
            docPageButton.setVisible(false);
            docPageButton.setDisable(true);
        }
    }

    void AddCulturalContentCards() {
        culturalContentContainer.getChildren().clear();
        List<CulturalContent> culturalContents = getDao().getCulturalContent(route);
        if (culturalContents != null) {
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
        } else {
            Label noContentLabel = new Label("No cultural content found");
            noContentLabel.setAlignment(Pos.CENTER);
            noContentLabel.setFont(ptUIRootFont);
            noContentLabel.setPrefSize(300, 40);
            culturalContentContainer.getChildren().add(noContentLabel);
        }

    }

    void setupAddCulturalContentScene(AddCulturalContentController controller) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/addCulturalContent.fxml"));
        fxmlLoader.setController(controller);
        Parent root = fxmlLoader.load();
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setTitle("Add Cultural Content");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    void goDocPage() throws IOException {
        /* https://stackoverflow.com/questions/5226212/how-to-open-url-in-default-webbrowser-using-java
        try {
            URI website = new URI(route.getWebpage());
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop desktop = Desktop.getDesktop();
                desktop.browse(website);
            }
        } catch (URISyntaxException | IOException e) {
            e.printStackTrace();
        } */
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            Runtime rt = Runtime.getRuntime();
            rt.exec("rundll32 url.dll,FileProtocolHandler " + route.getWebpage());

        } else if (os.contains("mac")) {
            Runtime rt = Runtime.getRuntime();
            rt.exec("open " + route.getWebpage());
        } else if (os.contains("nux") || os.contains("lin")) {
            Runtime rt = Runtime.getRuntime();
            String[] browsers = { "google-chrome", "firefox", "mozilla", "epiphany", "konqueror",
                    "netscape", "opera", "links", "lynx" };
            StringBuffer cmd = new StringBuffer();
            for (int i = 0; i < browsers.length; i++)
                if(i == 0)
                    cmd.append(String.format(    "%s \"%s\"", browsers[i], route.getWebpage()));
                else
                    cmd.append(String.format(" || %s \"%s\"", browsers[i], route.getWebpage()));
            // If the first didn't work, try the next browser and so on
            rt.exec(new String[] { "sh", "-c", cmd.toString() });
        }

    }

    @FXML
    void handleAddCulturalContent() throws IOException {
        AddCulturalContentController controller = new AddCulturalContentController(route, getDao());
        setupAddCulturalContentScene(controller);
    }

    @FXML
    void handleRefreshCulturalContent() throws IOException {
       AddCulturalContentCards();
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

