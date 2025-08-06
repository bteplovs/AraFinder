import data.DataService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui.ExploreController;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/Explore.fxml"));
        fxmlLoader.setController(new ExploreController());
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Explore!");
        stage.setScene(scene);
        stage.show();
        DataService dataService = new DataService();
    }

    public static void main(String[] args) {
        launch();
    }
}
