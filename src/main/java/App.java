import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import ui.ScreensController;
import ui.WelcomeController;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {


        ScreensController mainContainer = new ScreensController(primaryStage);

        AnchorPane root = new AnchorPane();
        root.getChildren().addAll(mainContainer);

        Scene scene = new Scene(root,600,400);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        mainContainer.setScreen(new WelcomeController());
    }

    public static void main(String[] args) {
        launch();
    }
}
