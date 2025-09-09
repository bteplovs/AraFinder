package ui;

import data.Dao;
import data.MapPoint;
import data.MapRoute;
import data.Trip;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.CheckListView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


// TODO: Future consideration: what happens if someone wants to change their trip or make a mistake
// TODO: Give user confirmation that the trip was saved.

// TODO: add CRUD, potential create mode, edit mode, read mode.. add delete button, add reset (checks if changes are made on the form and if true activate reset button to how the trip was opened)

public class TripPlannerController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripPlannerController.class);

    boolean editMode = false;
    Trip editedTrip;
    MapPoint selectedMapRoute;

    @FXML private Label pointNameLabel;
    @FXML private Label pointDescriptionLabel;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextArea notesTextArea;
    @FXML private CheckListView<String> gearListView;
    @FXML private Button SaveTripButton;
    @FXML private Button addGearButton;
    @FXML private Button removeGearButton;
    @FXML private TextField tripNameTxtField;
    @FXML private TextField addGearTxtField;

    public TripPlannerController() {}

    public TripPlannerController(MapPoint mapRoute) {
        this.selectedMapRoute = mapRoute;
    }

    public TripPlannerController(Trip trip) {
        this.editMode = true;
        this.editedTrip = trip;
    }


    @FXML
    private void initialize() {

        if (editMode) {
            pointNameLabel.setText(editedTrip.getDestination().getName());
            pointDescriptionLabel.setText(editedTrip.getDestination().getDescription());

            tripNameTxtField.setText(editedTrip.getTripName());
            startDatePicker.setValue(editedTrip.getStartDate());
            endDatePicker.setValue(editedTrip.getEndDate());
            notesTextArea.setText(editedTrip.getNotes());

            Map<String, Boolean> gearState = editedTrip.getGear();
            gearListView.setItems(FXCollections.observableArrayList(gearState.keySet()));
            gearState.forEach((item, checked) -> {
                if (checked) {
                    gearListView.getCheckModel().check(item);
                }
            });
        }

//        pointNameLabel.setText(selectedMapRoute.getName());
//        pointDescriptionLabel.setText(selectedMapRoute.getDescription());

        pointNameLabel.setText("<Datapoint>");
        pointDescriptionLabel.setText("Description of datapoint");

        addGearButton.setDisable(true);
        SaveTripButton.setDisable(true);

        validName(tripNameTxtField);
        validDates(startDatePicker, endDatePicker);

        // Disables button unless an item has been selected.
        disableButtonIfNoSelection(removeGearButton, gearListView);

        // activates add button only when text appears in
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

        gearListView.prefHeightProperty().bind(
                Bindings.size(gearListView.getItems())
                        .multiply(gearListView.getFixedCellSize())
                        .add(2) // For borders
        );

        //TODO: dyanamic resizing based on the amount of text in the text area!?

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

    private HashMap<String, Boolean> createGearMap(CheckListView<String> gearList) {
        HashMap<String, Boolean> gearState = new HashMap<>();
        for (String item : gearList.getItems()) {
            boolean checked = gearList.getCheckModel().isChecked(item);
            gearState.put(item, checked);
        }
        return gearState;
    }

    //TODO: Add trip itself to constructor!

    @FXML
    private void handleButtonSave() {
        if (!isFormValid()) { return; }

        String tripName = tripNameTxtField.getText().trim();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        String description = notesTextArea.getText();
        HashMap<String, Boolean> gearList = createGearMap(gearListView);



        if (editMode) {
            editedTrip.setTripName(tripName);
            editedTrip.setStartDate(startDate);
            editedTrip.setEndDate(endDate);
            editedTrip.setNotes(description);
            editedTrip.setGear(gearList);
        } else {
            // TODO: once the DAO method is ready just pass the parameters to method and return a trip...
            Trip trip = new Trip(
                    tripName,
                    startDate,
                    endDate,
                    description,
                    gearList,
                    0.0F,
                    0.0F,
                    selectedMapRoute);
            getDao().saveTrip(trip);
        }

        clearFields();
        successPopup(tripName);

        // TODO: boot to trip page in future!
        getNavigationManager().setScreen(new ExploreController());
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
    private void handleAddGear() {
        handleAddItem(addGearTxtField, gearListView);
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

        notesTextArea.clear();
        addGearTxtField.clear();

        gearListView.getItems().clear();

        notesTextArea.clear();
        SaveTripButton.setDisable(true);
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
