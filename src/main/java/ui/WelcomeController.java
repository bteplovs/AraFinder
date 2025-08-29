package ui;

import javafx.fxml.FXML;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WelcomeController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(WelcomeController.class);

    @FXML
    private void onContinueButtonClicked() {
        getNavigationManager().setScreen(new ExploreController());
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
