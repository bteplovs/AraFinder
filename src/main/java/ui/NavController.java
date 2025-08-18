package ui;

import javafx.fxml.FXML;

public class NavController {

    private ScreensController screensController;

    public NavController(ScreensController screensController) {
        this.screensController = screensController;
    }

    @FXML
    public void openExplore() {
        screensController.setScreen(new ExploreController());
    }

    @FXML
    public void openTrips() {
        screensController.setScreen(new TripsController());
    }

}
