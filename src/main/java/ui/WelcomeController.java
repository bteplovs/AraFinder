package ui;

import javafx.fxml.FXML;

public class WelcomeController extends ScreenController {
    @FXML
    private void onContinueButtonClicked() {
        getScreensController().setScreen(new ExploreController());
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/welcome.fxml";
    }

    @Override
    public String getTitle() {
        return "WELCOME";
    }
}
