package ui;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// TODO: Add this controller + fxml. dont forget to accept param for trip id.
public class TripPlannerController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripPlannerController.class);

    @Override
    public String getFxmlFile() {
        // TODO: ADD FXML
        return "";
    }


    @Override
    public String getTitle() {
        // TODO: ADD FXML
        return "";
    }

    @Override
    public Screen getScreenId() {
        return Screen.TRIP;
    }
}
