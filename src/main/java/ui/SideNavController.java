package ui;

import javafx.fxml.FXML;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SideNavController {

    private static final Logger logger = LogManager.getLogger(SideNavController.class);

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
