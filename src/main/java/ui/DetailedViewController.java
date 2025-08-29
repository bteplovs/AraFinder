package ui;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// TODO: Add this controller + fxml. dont forget to accept param for walk/hut/campsite
public class DetailedViewController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(DetailedViewController.class);

    @Override
    public String getFxmlFile() {
        // TODO: ADD FXML
        return "";
    }

    @Override
    public String getTitle() {
        return "";
    }

    @Override
    public Screen getScreenId() {
        return Screen.DETAILED;
    }
}

