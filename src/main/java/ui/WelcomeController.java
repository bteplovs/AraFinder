package ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class WelcomeController {


    private Stage stage;

    public void init(Stage stage) {
        this.stage = stage;
    }

    @FXML
    private void onContinueButtonClicked() {
        try {
            FXMLLoader Loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));

            Parent mainWindowParent = Loader.load();
            Scene scene = new Scene(mainWindowParent);

            MainController mainController = Loader.getController();
            mainController.init(stage);

            stage.setScene(scene);
            stage.sizeToScene();
            stage.setResizable(true);
            stage.show();
        } catch (IOException e) {
            // TODO:  logging
            e.printStackTrace();

        }
    }
}
