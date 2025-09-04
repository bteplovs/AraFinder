package ui;

import data.Dao;
import data.Trip;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.util.ArrayList;


// TODO: Future consideration: what happens if someone wants to change their trip or make a mistake
// TODO: Give user confirmation that the trip was saved.

// TODO: add CRUD, potential create mode, edit mode, read mode.. add delete button, add reset (checks if changes are made on the form and if true activate reset button to how the trip was opened)

public class TripPlannerController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripPlannerController.class);

    Dao dao;

    @FXML private Label pointNameLabel;
    @FXML private Label pointDescriptionLabel;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private ListView<String> notesListView;
    @FXML private ListView<String> gearListView;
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

        validName(tripNameTxtField);
        validDates(startDatePicker, endDatePicker);

        // Disables button unless an item has been selected.
        disableButtonIfNoSelection(removeNotesButton, notesListView);
        disableButtonIfNoSelection(removeGearButton, gearListView);

        // activates add button only when text appears in
        activateButtonIfText(addNotesTxtField, addNotesButton);
        activateButtonIfText(addGearTxtField, addGearButton);

        //Listens for all essential trip fields to be full then activate save button
        //TODO: refactor
        tripNameTxtField.textProperty().addListener((obs, oldVal, newVal) -> {
            validName(tripNameTxtField);
            updateSaveButtonState();
        });
        startDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            validDates(startDatePicker, endDatePicker);
            updateSaveButtonState();
        });
        endDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            validDates(startDatePicker, endDatePicker);
            updateSaveButtonState();
        });


        // allows the list views to dynamically resize based on the number of elements they contain.
        notesListView.prefHeightProperty().bind(
                Bindings.size(notesListView.getItems())
                        .multiply(notesListView.getFixedCellSize())
                        .add(2) // For borders
        );

        gearListView.prefHeightProperty().bind(
                Bindings.size(gearListView.getItems())
                        .multiply(gearListView.getFixedCellSize())
                        .add(2) // For borders
        );
    }

    private void disableButtonIfNoSelection(Button button, ListView<?> listView) {
        button.disableProperty().bind(listView.getSelectionModel().selectedItemProperty().isNull());
    }

    private void activateButtonIfText(TextField tf, Button button) {
        tf.textProperty().addListener((obs, oldText, newText) ->
                button.setDisable(newText.trim().isEmpty())
        );
    }

    private void updateSaveButtonState() {
        SaveTripButton.setDisable(!isFormValid());
    }

    private boolean validName(TextField tf) {
        if (tf.getText().trim().isEmpty()) {
            tf.setStyle("-fx-text-box-border: red;");
            return false;
        } else {
            tf.setStyle("-fx-text-box-border: green;");
            return true;
        }
    }

    private boolean validDates(DatePicker startDatePicker, DatePicker endDatePicker) {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();

        boolean isValid = start != null && end != null && !end.isBefore(start);

        if (isValid) {
            startDatePicker.getEditor().setStyle("-fx-border-color: green;");
            endDatePicker.getEditor().setStyle("-fx-border-color: green;");
        } else {
            startDatePicker.getEditor().setStyle("-fx-border-color: red;");
            endDatePicker.getEditor().setStyle("-fx-border-color: red;");
        }

        return isValid;
    }


    //TODO: Add trip itself to constructor!

    @FXML
    private void handleButtonSave() {
        if (!isFormValid()) { return; }

        String tripName = tripNameTxtField.getText().trim();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        Trip trip = new Trip(
                // mapPoint object saved here too!
                tripName,
                startDate,
                endDate,
                new ArrayList<>(notesListView.getItems()),
                new ArrayList<>(gearListView.getItems()),
                0.0f,
                0.0f);

        clearFields();
        getDao().saveTrip(trip);

        successPopup(tripName);

        // TODO: Boot the user out of plan trip page because why would user stay on the page of the trip they just planned?!

    }

    @FXML
    private void handleButtonClear() {
        clearFields();
    }

    private boolean isFormValid() {
        boolean isNameValid = validName(tripNameTxtField);
        boolean areDatesValid = validDates(startDatePicker, endDatePicker);
        return isNameValid && areDatesValid;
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
        text = text.substring(0, 1).toUpperCase() + text.substring(1);
        if (!text.isEmpty()) {
            listView.getItems().add(text);
            textField.clear();
        }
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

    private void successPopup(String tripName) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Trip Saved");
        alert.setHeaderText(null);
        alert.setContentText(tripName + " has been successfully saved!");
        alert.showAndWait();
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
