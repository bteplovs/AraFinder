package ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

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
            System.out.println(e.getMessage());
        }
    }

    public void toggleNavIsVisible(boolean isVisible) {
        this.navIsVisible = isVisible;
        if (isVisible) {
            this.setLeft(null);

        } else{
            this.setLeft(null);
        }
        setLeft();

    }


}
