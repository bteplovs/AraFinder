package ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SideNavController {

    private static final Logger logger = LogManager.getLogger(SideNavController.class);

    private NavigationManager navigationManager;

    @FXML
    private Button tripsNavButton;

    @FXML
    private Button exploreNavButton;

    @FXML
    private Button mapNavButton;

    @FXML Button weatherNavButton;

    public SideNavController(NavigationManager navigationManager) {
        this.navigationManager = navigationManager;
    }

    @FXML
    private void initialize() {
        hideSelectedNavButton();

        tripsNavButton.setOnAction((event) -> {
            navigationManager.setScreen(new TripsController());
            hideSelectedNavButton();
        });

        exploreNavButton.setOnAction((event) -> {
            navigationManager.setScreen(new ExploreController());
            hideSelectedNavButton();
        });

        mapNavButton.setOnAction((event) -> {
            navigationManager.setScreen(new MapController());
            hideSelectedNavButton();
        });

        weatherNavButton.setOnAction((event) -> {
            navigationManager.setScreen(new WeatherForecastController());
            hideSelectedNavButton();
        });
    }

    private void hideSelectedNavButton() {
        ScreenController current = navigationManager.getCurrentScreen();

        tripsNavButton.setDisable(current.getScreenId().equals(Screen.TRIPS));
        exploreNavButton.setDisable(current.getScreenId().equals(Screen.EXPLORE));
        mapNavButton.setDisable(current.getScreenId().equals(Screen.MAP));
    }


    @FXML
    public void onExitButtonClicked() {
        Platform.exit();
    }
}
