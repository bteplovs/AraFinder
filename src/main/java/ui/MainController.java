package ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private BorderPane rootPane;

    private Stage stage;


    public void init(Stage stage) {
        this.stage = stage;
        launchExploreScreen();
    }


    @FXML
    private void openExplore() {
        launchExploreScreen();
    }

    @FXML
    private void openTrips() {
        launchTripsScreen();
    }


    public void launchExploreScreen() {
        launchScreen(new ExploreController(this));
    }

    public void launchDetailedViewScreen() {
        // TODO: Will need to pass param in to reference Walk/Hut/Campsite
        launchScreen(new DetailedViewController(this));
    }

    public void launchTripsScreen() {
        launchScreen(new TripsController(this));
    }

    public void launchTripPlannerControllerScreen() {
        // TODO: Will need to pass param in to reference Trip
        launchScreen(new TripPlannerController(this));
    }


    private void launchScreen(ScreenController controller) {
        try {
            FXMLLoader Loader = new FXMLLoader(getClass().getResource(controller.getFxmlFile()));
            // Set a controller factory that returns the given ScreenController.
            // This allows us to have screen controllers that take argument(s) in their
            // constructor.
            Loader.setControllerFactory(param -> controller);
            Parent setupParent = Loader.load();
            stage.setTitle(controller.getTitle());
            rootPane.setCenter(setupParent);
        } catch (IOException e) {
            System.err.println("Could not load screen: " + e.getMessage());
        }
    }
}
