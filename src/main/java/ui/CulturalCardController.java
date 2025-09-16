package ui;

import data.CulturalContent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.InputMismatchException;

public class CulturalCardController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(CulturalCardController.class);

    CulturalContent culturalContent;
    Font ptUIRootFont;

    @FXML private GridPane culturalContentPane;
    @FXML private Label textWall;
    @FXML private ImageView imageView;
    @FXML private Button moreInfoButton;


    public CulturalCardController() {
    }

    @FXML
    void initialize() {
        culturalContentPane.setAlignment(Pos.CENTER);
    }

    @FXML
    void setCulturalContent(CulturalContent culturalContent) {
        this.culturalContent = culturalContent;
    }

    @FXML
    void setSceneDetails() {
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
        try {
            InputStream fontStream = getClass().getResourceAsStream("/fonts/pt-root-ui.light.ttf");
            this.ptUIRootFont = Font.loadFont(fontStream, 14);
        } catch ( InputMismatchException e ) {
            e.printStackTrace();
        }
        textWall.setFont(ptUIRootFont);
        moreInfoButton.setFont(ptUIRootFont);

    }

    @FXML
    void onMouseHovered() {
        culturalContentPane.setStyle( "-fx-border-color: black; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-style: solid; " +
                        "-fx-border-radius: 5; " +
                        "-fx-border-insets: 8;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(17,245,59,0.1), 20, 0, 0, 5)");
    }

    @FXML
    void onMouseLeft() {
        culturalContentPane.setStyle("-fx-border-color:#808080; " +
                "-fx-background-color: white;" +
                "-fx-border-width: 0.5; " +
                "-fx-border-style: solid; " +
                "-fx-border-radius: 5; " +
                "-fx-border-insets: 8;" +
                "-fx-background-radius: 5");
    }

    @FXML
    void onInfoButtonClicked() throws IOException {
        /* try {
            URI website = new URI(culturalContent.getUrl());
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
            rt.exec("rundll32 url.dll,FileProtocolHandler " + culturalContent.getUrl());

        } else if (os.contains("mac")) {
            Runtime rt = Runtime.getRuntime();
            rt.exec("open " + culturalContent.getUrl());
        } else if (os.contains("nux") || os.contains("lin")) {
            Runtime rt = Runtime.getRuntime();
            String[] browsers = { "google-chrome", "firefox", "mozilla", "epiphany", "konqueror",
                    "netscape", "opera", "links", "lynx" };
            StringBuffer cmd = new StringBuffer();
            for (int i = 0; i < browsers.length; i++)
                if(i == 0)
                    cmd.append(String.format(    "%s \"%s\"", browsers[i], culturalContent.getUrl()));
                else
                    cmd.append(String.format(" || %s \"%s\"", browsers[i], culturalContent.getUrl()));
            // If the first didn't work, try the next browser and so on
            rt.exec(new String[] { "sh", "-c", cmd.toString() });
        }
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
