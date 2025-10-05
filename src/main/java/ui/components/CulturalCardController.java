package ui.components;

import data.Dao;
import data.model.CulturalContent;
import data.model.MapPoint;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.apache.commons.lang3.NotImplementedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ui.AddCulturalContentController;
import ui.DetailedViewController;

import java.io.IOException;

/** The controller for each card of cultural content shown in the detailed view screen */
public class CulturalCardController {

    private static final Logger logger = LogManager.getLogger(CulturalCardController.class);

    CulturalContent culturalContent;
    DetailedViewController detailedViewController;
    Dao dao;
    MapPoint point;

    @FXML private GridPane culturalContentPane;
    @FXML private Label textWall;
    @FXML private ImageView imageView;


    @FXML
    void initialize() {
        culturalContentPane.setAlignment(Pos.CENTER);
    }

    public void setCardVariables(CulturalContent culturalContent, DetailedViewController detailedViewController, Dao dao, MapPoint point) {
        this.culturalContent = culturalContent;
        this.detailedViewController = detailedViewController;
        this.dao = dao;
        this.point = point;
    }

    /**
     * Sets the visual details of the cultural Content Card including border and background.
     */
    public void setSceneDetails() {
        textWall.setText(culturalContent.getInfo());
        culturalContentPane.setStyle("-fx-border-color: #808080; " +
                "-fx-border-width: 0.5; " +
                "-fx-border-style: solid; " +
                "-fx-border-radius: 5; " +
                "-fx-border-insets: 8;" +
                "-fx-background-color: white;" +
                "-fx-background-radius: 5"
        );
        Image image = new Image(culturalContent.getImage());
        imageView.setImage(image);

    }

    @FXML
    private void handleDeleteContent() {
        throw new NotImplementedException();
    }

    @FXML
    private void handleEditContent() throws IOException {
        AddCulturalContentController controller =
                new AddCulturalContentController(point, dao);
        FXMLLoader fxmlLoader =
                new FXMLLoader(getClass().getResource("/fxml/addCulturalContent.fxml"));
        fxmlLoader.setController(controller);
        controller.setDetailedViewController(detailedViewController);
        Parent root = fxmlLoader.load();
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setTitle("Add Cultural Content");
        stage.setScene(scene);
        stage.show();
    }


    /**
     * Handles the event that the info button is clicked. Gets the operating system (windows, linux, mac) and based
     * on this, opens the URL that is stored for the specific cultural content. Inspired from stack overflow
     * <a href="https://stackoverflow.com/questions/5226212/how-to-open-url-in-default-webbrowser-using-java">...</a>
     *
     * @throws IOException if opening the url fails
     */
    @FXML
    void onInfoButtonClicked() throws IOException {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            Runtime rt = Runtime.getRuntime();
            rt.exec("rundll32 url.dll,FileProtocolHandler " + culturalContent.getUrl());
        } else if (os.contains("mac")) {
            Runtime rt = Runtime.getRuntime();
            rt.exec("open " + culturalContent.getUrl());
        } else if (os.contains("nux") || os.contains("lin")) {
            Runtime rt = Runtime.getRuntime();
            String[] browsers = { "google-chrome", "firefox", "mozilla", "epiphany", "konqueror",
                    "netscape", "opera", "links", "lynx" };
            StringBuilder cmd = new StringBuilder();
            for (int i = 0; i < browsers.length; i++)
                if(i == 0)
                    cmd.append(String.format(    "%s \"%s\"", browsers[i], culturalContent.getUrl()));
                else
                    cmd.append(String.format(" || %s \"%s\"", browsers[i], culturalContent.getUrl()));
            // If the first didn't work, try the next browser and so on
            rt.exec(new String[] { "sh", "-c", cmd.toString() });
        }
    }
}
