package ui;

public class TripsController extends ScreenController {

    public TripsController(MainController mainController) {
        super(mainController);
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/trips.fxml";
    }

    @Override
    public String getTitle() {
        return "My Trips";
    }
}
