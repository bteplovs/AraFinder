package ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** The controller for the welcome screen, which is the first screen you see when you open the app */
public class WelcomeController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(WelcomeController.class);

    @FXML GridPane welcomeGridPane;
    @FXML Pane landingImagePane;

    @FXML
    private void initialize() {

        // rounded corners
        Rectangle roundedRectangle = new Rectangle();
        roundedRectangle.setArcHeight(20);
        roundedRectangle.setArcWidth(20);

        roundedRectangle.widthProperty().bind(landingImagePane.widthProperty());
        roundedRectangle.heightProperty().bind(landingImagePane.heightProperty());

        landingImagePane.setClip(roundedRectangle);

        // Had problems with window not resizing on load I think it was because of the logic above
        Platform.runLater(() -> welcomeGridPane.requestLayout());

    }

    @FXML
    private void onContinueButtonClicked() {
        getNavigationManager().setScreen(new ExploreController());
        getNavigationManager().setSideNavIsVisible(true);
    }

    @FXML
    private void onLicensesClicked() {
        getNavigationManager().openPopupWindow(new LicensesController());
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
