package ui;

import data.DataService;
import data.Trip;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// TODO: Add this controller + fxml. dont forget to accept param for trip id.
public class TripPlannerController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripPlannerController.class);

    private final DataService dataService;

    public TripPlannerController() { dataService = new DataService(); }

    @FXML private Label labelTripName;
    @FXML private Label labelTripDescription;
    @FXML private DatePicker dateStartDate;
    @FXML private DatePicker dateEndDate;
    @FXML private ListView<String> listNotes;
    @FXML private ListView<String> listGear;
    @FXML private Button buttonClear;
    @FXML private Button buttonSave;

    @FXML
    private void initialize() {
        // TODO: Initialise the screen with selected trip params!
    }

    @FXML
    private void handleButtonSave() {
        // TODO: create a trip object and save it to all trips
    }

    @FXML
    private void handleButtonClear() {
        // TODO: clear all fields of information
    }

    private boolean checkFields() {
        //Todo: Check all fields of trip planning
        return false;
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/tripPlanner.fxml";
    }

    @Override
    public String getTitle() {
        return "Trip Planner";
    }
}