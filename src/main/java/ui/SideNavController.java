package ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;


public class SideNavController {

    private NavigationManager navigationManager;

    @FXML
    private Button tripsNavButton;

    @FXML
    private Button exploreNavButton;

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
    }

    private void hideSelectedNavButton() {
        ScreenController current = navigationManager.getCurrentScreen();

        tripsNavButton.setDisable(current.getScreenId().equals(Screen.TRIPS));
        exploreNavButton.setDisable(current.getScreenId().equals(Screen.EXPLORE));
    }


    @FXML
    public void onExitButtonClicked() {
        Platform.exit();
    }

    @FXML
    public void openTrips() {
        navigationManager.setScreen(new TripsController());
    }

}
