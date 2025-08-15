import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui.WelcomeController;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader Loader = new FXMLLoader(getClass().getResource("/fxml/welcome.fxml"));
        Parent root = Loader.load();
        WelcomeController welcomeController = Loader.getController();
        welcomeController.init(primaryStage);
        Scene scene = new Scene(root, 600, 400);
        primaryStage.setTitle("Welcome To AraFinder!");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
