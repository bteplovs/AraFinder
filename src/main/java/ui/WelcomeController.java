package ui;

import data.Difficulty;
import data.Point;
import data.WalkingRoute;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Line;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.Duration;

public class WelcomeController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(WelcomeController.class);


    @FXML
    private Label araFinderText;
    @FXML
    private Button continueButton;
    @FXML
    private ImageView hikingImageView;
    @FXML
    private ImageView iconImageView;
    @FXML
    private GridPane welcomeGridPane;
    @FXML
    private Line navigationBorder;

    @FXML
    private void initialize() {


        hikingImageView.setPreserveRatio(true);
        hikingImageView.fitWidthProperty().bind(welcomeGridPane.widthProperty().multiply(0.7));
        hikingImageView.fitHeightProperty().bind(welcomeGridPane.heightProperty().multiply(1));


        iconImageView.setPreserveRatio(true);
        iconImageView.fitWidthProperty().bind(welcomeGridPane.widthProperty().multiply(0.25));
        iconImageView.fitHeightProperty().bind(welcomeGridPane.heightProperty().multiply(0.4));

        continueButton.prefWidthProperty().bind(welcomeGridPane.widthProperty().multiply(0.18));
        continueButton.prefHeightProperty().bind(welcomeGridPane.heightProperty().multiply(0.1));

        araFinderText.scaleXProperty().bind(welcomeGridPane.widthProperty().divide(600));
        araFinderText.scaleYProperty().bind(welcomeGridPane.heightProperty().divide(300));

        navigationBorder.scaleYProperty().bind(welcomeGridPane.heightProperty());

        // Additional colors - #34b8fa #e8f6fc
        welcomeGridPane.setStyle("-fx-background-color: #d9f2fc;");

    }

    @FXML
    private void onContinueButtonClicked() {
        WalkingRoute wr = null;
        URL url = null;
        String webpage = "https://www.doc.govt.nz/parks-and-recreation/places-to-go/central-north-island/places/tongariro-national-park/things-to-do/tracks/round-the-mountain-track/";
        try {
            URI uri = new URI("https://unsplash.com/photos/brown-dirt-road-between-green-grass-and-trees-during-daytime-H8vhhepiiaU");
            url = uri.toURL();
            int duration = 5;
            wr =  new WalkingRoute(1, "Great Walk 101", "Great Walk FR Guys",
                    new Point(1.0, 1.0), webpage, null, "route", 20,
                    Difficulty.EASY, duration, 3, 6, WalkingRoute.RouteType.ONE_WAY);
        } catch (URISyntaxException | MalformedURLException | RuntimeException e) {
            e.printStackTrace();
        }
        getNavigationManager().setScreen(new DetailedViewController(wr));
        //getNavigationManager().setScreen(new ExploreController());
        getNavigationManager().setSideNavIsVisible(true);
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/welcome.fxml";
    }

    @Override
    public String getTitle() {
        return "WELCOME";
    }

    @Override
    public Screen getScreenId() {
        return Screen.WELCOME;
    }
}
