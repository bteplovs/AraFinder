import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import ui.NavigationManager;
import ui.WelcomeController;

import java.io.IOException;
import java.util.Objects;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        NavigationManager navigationManager = new NavigationManager(primaryStage);

        AnchorPane root = new AnchorPane();
        root.getChildren().addAll(navigationManager);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);

        // Set minimum window size
        primaryStage.setMinWidth(600);
        primaryStage.setMinHeight(400);

        // set window size
        primaryStage.setWidth(1200.0);
        primaryStage.setHeight(800.0);

        try {
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/assets/Icon.png")));
            primaryStage.getIcons().add(icon);
        } catch (Exception e) {
            System.err.println("Error loading icon: " + e.getMessage());
        }

        // Bind the size of the Containing screen controller to the width of the window
        // This allows resizing of elements
        navigationManager.prefWidthProperty().bind(primaryStage.widthProperty());
        navigationManager.prefHeightProperty().bind(primaryStage.heightProperty());

        navigationManager.setScreen(new WelcomeController());
    }

    public static void main(String[] args) {
        launch();
    }
}
