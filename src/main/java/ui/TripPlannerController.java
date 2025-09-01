package ui;

import data.Trip;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.util.ArrayList;


// TODO: Future consideration: what happens if someone wants to change their trip or make a mistake
// TODO: Give user confirmation that the trip was saved.

public class TripPlannerController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripPlannerController.class);

    // private final DataService dataService;

    // Dao dao = this.getDao();

    public TripPlannerController() {
        // dataService = new DataService();
    }

    @FXML private Label pointNameLabel;
    @FXML private Label pointDescriptionLabel;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private ListView<String> notesListView;
    @FXML private ListView<String> gearListView;
    @FXML private Button clearFieldsButton;
    @FXML private Button SaveTripButton;
    @FXML private Button addNotesButton;
    @FXML private Button addGearButton;
    @FXML private Button removeNotesButton;
    @FXML private Button removeGearButton;
    @FXML private TextField tripNameTxtField;
    @FXML private TextField addNotesTxtField;
    @FXML private TextField addGearTxtField;

    @FXML
    private void initialize() {
        pointNameLabel.setText("Point");
        pointDescriptionLabel.setText("This is a description");

        addNotesButton.setDisable(true);
        addGearButton.setDisable(true);
        SaveTripButton.setDisable(true);

        removeNotesButton.disableProperty().bind(
                notesListView.getSelectionModel().selectedItemProperty().isNull()
        );

        removeGearButton.disableProperty().bind(
                gearListView.getSelectionModel().selectedItemProperty().isNull()
        );

        addNotesTxtField.textProperty().addListener((obs, oldText, newText) ->
                addNotesButton.setDisable(newText.trim().isEmpty())
        );

        addGearTxtField.textProperty().addListener((obs, oldText, newText) ->
                addGearButton.setDisable(newText.trim().isEmpty())
        );

        tripNameTxtField.textProperty().addListener((obs, oldVal, newVal) -> updateSaveButtonState());
        startDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> updateSaveButtonState());
        endDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> updateSaveButtonState());
    }

    private void updateSaveButtonState() {
        SaveTripButton.setDisable(!checkFields());
    }

    @FXML
    private void handleButtonSave() {
        if (!checkFields()) {
            return;
        }

        String tripName = tripNameTxtField.getText().trim();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        Trip trip = new Trip(
                tripName,
                startDate,
                endDate,
                new ArrayList<>(notesListView.getItems()),
                new ArrayList<>(gearListView.getItems()),
                0.0f,  // Replace with real coordinates
                0.0f);

        System.out.println(trip.toString());
        clearFields();
        // dao.saveTrip(trip)
    }

    @FXML
    private void handleButtonClear() {
        clearFields();
    }

    private boolean checkFields() {
        String tripName = tripNameTxtField.getText().trim();
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();

        return !tripName.isEmpty()
                && start != null
                && end != null
                && !end.isBefore(start);
    }

    @FXML
    private void handleAddNote() {
        handleAddItem(addNotesTxtField, notesListView);
    }

    @FXML
    private void handleAddGear() {
        handleAddItem(addGearTxtField, gearListView);
    }

    @FXML
    private void handleRemoveNote() {
        handleRemoveItem(notesListView);
    }

    @FXML
    private void handleRemoveGear() {
        handleRemoveItem(gearListView);
    }

    private void handleRemoveItem(ListView<String> listView) {
        String selected = listView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            listView.getItems().remove(selected);
        }
    }

    private void handleAddItem(TextField textField, ListView<String> listView) {
        String text = textField.getText().trim();
        if (!text.isEmpty()) {
            listView.getItems().add(text);
            textField.clear();
        }
        // TODO: capitlize first letter of field, change font family and size
    }

    private void clearFields() {
        tripNameTxtField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);

        addNotesTxtField.clear();
        addGearTxtField.clear();

        notesListView.getItems().clear();
        gearListView.getItems().clear();

        SaveTripButton.setDisable(true);
        addNotesButton.setDisable(true);
        addGearButton.setDisable(true);
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/tripPlanner.fxml";
    }


    @Override
    public String getTitle() {
        return "Trip Planner";
    }

    @Override
    public Screen getScreenId() {
        return Screen.TRIP;
    }
}
