package ui;

import javafx.fxml.FXML;

public class SideNavController {

    private NavigationManager navigationManager;

    public SideNavController(NavigationManager navigationManager) {
        this.navigationManager = navigationManager;
    }

    @FXML
    public void openExplore() {
        navigationManager.setScreen(new ExploreController());
    }

    @FXML
    public void openTrips() {
        navigationManager.setScreen(new TripsController());
    }

}
