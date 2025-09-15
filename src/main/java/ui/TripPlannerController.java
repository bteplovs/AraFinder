package ui;

import data.MapPoint;
import data.Trip;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.CheckListView;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class TripPlannerController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripPlannerController.class);

    boolean editMode = false;
    Trip editedTrip;
    MapPoint selectedMapRoute;

    @FXML private Label pointNameLabel;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextArea notesTextArea;
    @FXML private CheckListView<String> gearListView;
    @FXML private Button SaveTripButton;
    @FXML private Button addGearButton;
    @FXML private Button removeGearButton;
    @FXML private Button resetFormButton;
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
            loadTripIntoForm(editedTrip);
        } else {
            pointNameLabel.setText(selectedMapRoute.getName());
        }

        addGearButton.setDisable(true);
        SaveTripButton.setDisable(true);

        validName(tripNameTxtField);
        validDates(startDatePicker, endDatePicker);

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

        disableButtonIfNoSelection(removeGearButton, gearListView);
        activateButtonIfText(addGearTxtField, addGearButton);

        gearListView.prefHeightProperty().bind(
                Bindings.size(gearListView.getItems())
                        .multiply(gearListView.getFixedCellSize())
                        .add(2) // For borders
        );

        if (editMode) {
            BooleanProperty formChanged = new SimpleBooleanProperty(false);
            resetFormButton.disableProperty().bind(formChanged.not());

            tripNameTxtField.textProperty().addListener((obs, oldVal, newVal) -> formChanged.set(true));
            startDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> formChanged.set(true));
            endDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> formChanged.set(true));
            notesTextArea.textProperty().addListener((obs, oldVal, newVal) -> formChanged.set(true));

            gearListView.getItems().addListener((ListChangeListener<String>) c -> formChanged.set(true));
            gearListView.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> formChanged.set(true));

            resetFormButton.setOnAction(e -> {
                loadTripIntoForm(editedTrip);
                formChanged.set(false);
            });
        } else {
            resetFormButton.setDisable(true);
        }
    }

    private void loadTripIntoForm(Trip trip) {
        pointNameLabel.setText(trip.getDestination().getName());
        tripNameTxtField.setText(trip.getTripName());
        startDatePicker.setValue(trip.getStartDate());
        endDatePicker.setValue(trip.getEndDate());
        notesTextArea.setText(trip.getNotes());

        Map<String, Boolean> gearState = trip.getGear();
        gearListView.setItems(FXCollections.observableArrayList(gearState.keySet()));
        gearState.forEach((item, checked) -> {
            if (checked) {
                gearListView.getCheckModel().check(item);
            }
        });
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
            Trip trip = getDao().saveNewTrip(tripName,
                    startDate,
                    endDate,
                    selectedMapRoute);
            trip.setNotes(description);
            trip.setGear(gearList);
            getDao().saveTrip(trip);
        }
        clearFields();
        successPopup(tripName);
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
