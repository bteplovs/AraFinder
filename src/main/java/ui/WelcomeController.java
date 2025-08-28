package ui;

import javafx.fxml.FXML;

public class WelcomeController extends ScreenController {
    @FXML
    private void onContinueButtonClicked() {
        getScreensController().setScreen(new ExploreController());
        getScreensController().setSideNavIsVisible(true);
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
