package ui;

import data.DataService;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.*;

// TODO: Add this controller + fxml. dont forget to accept param for trip id.
public class TripPlannerController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripPlannerController.class);

    public TripPlannerController() { DataService dataService = new DataService();}

    @FXML
    Label labelTripName;
    @FXML
    Label labelTripDescription;
    @FXML
    DatePicker dateStartDate;
    @FXML
    DatePicker dateEndDate;
    @FXML
    ListView listNotes;
    @FXML
    ListView listGear;

    @FXML
    private void initialize() {
        return;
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
