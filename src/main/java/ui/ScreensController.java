package ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class ScreensController extends BorderPane {

    Stage stage;

    Boolean navIsVisible;

    public ScreensController(Stage stage) {
        super();
        this.stage = stage;
    }

    public void setScreen(ScreenController screenController) {
        try {
            FXMLLoader Loader = new FXMLLoader(getClass().getResource(screenController.getFxmlFile()));

            // set controller
            Loader.setControllerFactory(param -> screenController);
            screenController.setScreenParent(this);

            // set the title and content
            Parent loadScreen = Loader.load();
            stage.setTitle(screenController.getTitle());
            this.setCenter(loadScreen);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void toggleNavIsVisible(boolean isVisible) {
        this.navIsVisible = isVisible;
        if (isVisible) {
            try {
                FXMLLoader Loader = new FXMLLoader(getClass().getResource("/fxml/nav.fxml"));
                Loader.setControllerFactory(param -> new NavController(this));
                Parent loadNav = Loader.load();
                this.setLeft(loadNav);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            this.setLeft(null);
        }
    }


}
