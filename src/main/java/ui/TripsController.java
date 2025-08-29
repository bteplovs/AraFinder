package ui;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TripsController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripsController.class);

    @Override
    public String getFxmlFile() {
        return "/fxml/trips.fxml";
    }

    @Override
    public String getTitle() {
        return "My Trips";
    }

    @Override
    public Screen getScreenId() {
        return Screen.TRIPS;
    }
}
