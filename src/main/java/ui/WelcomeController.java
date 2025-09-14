package ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Line;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WelcomeController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(WelcomeController.class);


    @FXML
    private Label araFinderText;
    @FXML
    private Button continueButton;
    @FXML
    private Button weatherButton;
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

        weatherButton.prefWidthProperty().bind(welcomeGridPane.widthProperty().multiply(0.18));
        weatherButton.prefHeightProperty().bind(welcomeGridPane.heightProperty().multiply(0.1));

        araFinderText.scaleXProperty().bind(welcomeGridPane.widthProperty().divide(600));
        araFinderText.scaleYProperty().bind(welcomeGridPane.heightProperty().divide(300));

        navigationBorder.scaleYProperty().bind(welcomeGridPane.heightProperty());

        // Additional colors - #34b8fa #e8f6fc
        welcomeGridPane.setStyle("-fx-background-color: #d9f2fc;");

    }

    @FXML
    private void onContinueButtonClicked() {
        getNavigationManager().setScreen(new ExploreController());
        getNavigationManager().setSideNavIsVisible(true);
    }

    @FXML
    private void onWeatherButtonClicked() {
        getNavigationManager().setScreen(new WeatherForecastController());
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
