package ui.components;

import data.dao.SqlDao;
import data.dao.builder.CulturalContentBuilder;
import data.model.CulturalContent;
import data.model.MapPoint;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import ui.AddCulturalContentController;
import ui.DetailedViewController;

/** The controller for each card of cultural content shown in the detailed view screen */
public class CulturalCardController {

    private static final Logger logger = LogManager.getLogger(CulturalCardController.class);

    CulturalContent culturalContent;
    DetailedViewController detailedViewController;
    SqlDao<CulturalContent, @NotNull CulturalContentBuilder> dao;
    MapPoint point;

    @FXML private GridPane culturalContentPane;
    @FXML private Label textWall;
    @FXML private Label maoriTextWall;
    @FXML private ImageView imageView;
    @FXML private Button moreInfoButton;

    public CulturalCardController() {}

    @FXML
    void initialize() {
        culturalContentPane.setAlignment(Pos.CENTER);
    }

    public void setCardVariables(
            CulturalContent culturalContent,
            DetailedViewController detailedViewController,
            SqlDao<CulturalContent, @NotNull CulturalContentBuilder> dao,
            MapPoint point) {
        this.culturalContent = culturalContent;
        this.detailedViewController = detailedViewController;
        this.dao = dao;
        this.point = point;
        if (culturalContent.getUrl() == null) {
            moreInfoButton.setVisible(false);
        }
    }

    /**
     * Sets the visual details of the cultural Content Card including border and background.
     */
    public void setSceneDetails() {
        textWall.setText(culturalContent.getInfo());
        maoriTextWall.setText(culturalContent.getMaoriInfo());
        culturalContentPane.setStyle(
                "-fx-border-color: #808080; "
                        + "-fx-border-width: 0.5; "
                        + "-fx-border-style: solid; "
                        + "-fx-border-radius: 5; "
                        + "-fx-border-insets: 8;"
                        + "-fx-background-color: white;"
                        + "-fx-background-radius: 5");
        // If wrong file type masquerading as image added by accident, handle error appropriately
        Image image = null;
        try {
            image = new Image(culturalContent.getImage());
        } catch (Exception e) {
            logger.warn("Could not load image from cultural content", e);
            image = new Image(getClass().getResource("/assets/Icon.png").toString());
        }
        imageView.setImage(image);
    }

    @FXML
    void handleDeleteContent() {
        dao.delete(culturalContent);
        detailedViewController.addCulturalContentCards();
    }

    @FXML
    void handleEditContent() throws IOException {
        AddCulturalContentController controller = new AddCulturalContentController(point, dao);
        detailedViewController.setupAddCulturalContentScene(controller, true, culturalContent);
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
            String[] browsers = {
                "google-chrome",
                "firefox",
                "mozilla",
                "epiphany",
                "konqueror",
                "netscape",
                "opera",
                "links",
                "lynx"
            };
            StringBuilder cmd = new StringBuilder();
            for (int i = 0; i < browsers.length; i++)
                if (i == 0)
                    cmd.append(String.format("%s \"%s\"", browsers[i], culturalContent.getUrl()));
                else
                    cmd.append(
                            String.format(" || %s \"%s\"", browsers[i], culturalContent.getUrl()));
            // If the first didn't work, try the next browser and so on
            rt.exec(new String[] {"sh", "-c", cmd.toString()});
        }
    }
}
