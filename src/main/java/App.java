import data.Dao;
import data.DatabaseDao;
import data.dao.*;
import data.repository.DatabaseManager;
import java.io.IOException;
import java.util.Objects;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ui.NavigationManager;
import ui.WelcomeController;

public class App extends Application {

    private static final Logger logger = LogManager.getLogger(App.class);

    @Override
    public void start(Stage primaryStage) throws IOException {
        NavigationManager navigationManager = new NavigationManager(primaryStage);

        // Set the DAO
        // TODO: the dao will likely have some overhead when its being created so should be moved to
        // a run later.
        DatabaseManager database = new DatabaseManager();
        @Deprecated Dao dao = new DatabaseDao(database, true);
        navigationManager.setDao(dao);
        navigationManager.setCampsiteDao(new CampsiteDao(database));
        navigationManager.setHutDao(new HutDao(database));
        navigationManager.setWalkingRouteDao(new WalkingRouteDao(database));
        navigationManager.setTripDao(new TripDao(database));
        navigationManager.setCulturalContentDao(new CulturalContentDao(database));

        AnchorPane root = new AnchorPane();
        root.getChildren().addAll(navigationManager);

        Scene scene = new Scene(root);
        scene.getStylesheets()
                .add(
                        Objects.requireNonNull(getClass().getResource("/style/style.css"))
                                .toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setResizable(true);

        // set window size
        primaryStage.setWidth(1200.0);
        primaryStage.setHeight(800.0);

        // Sets the minimum size to 400 (content) + decoration
        primaryStage.setOnShown(
                e -> {
                    // Timeline is required for Linux to allow an adequate delay
                    Timeline timeline =
                            new Timeline(
                                    new KeyFrame(
                                            Duration.millis(150),
                                            event -> {
                                                double decorationWidth =
                                                        primaryStage.getWidth() - scene.getWidth();
                                                double decorationHeight =
                                                        primaryStage.getHeight()
                                                                - scene.getHeight();

                                                primaryStage.setMinWidth(600 + decorationWidth);
                                                primaryStage.setMinHeight(400 + decorationHeight);
                                            }));
                    timeline.play();
                });

        // Set icon of stage
        try {
            Image icon =
                    new Image(
                            Objects.requireNonNull(
                                    getClass().getResourceAsStream("/assets/Icon.png")));
            primaryStage.getIcons().add(icon);
        } catch (Exception e) {
            logger.warn("Failed to load icon", e);
        }

        // Bind the size of the Containing screen controller to the width of the window
        // This allows resizing of elements
        navigationManager.prefWidthProperty().bind(root.widthProperty());
        navigationManager.prefHeightProperty().bind(root.heightProperty());

        navigationManager.setScreen(new WelcomeController());
    }

    public static void main(String[] args) {
        launch();
    }
}
