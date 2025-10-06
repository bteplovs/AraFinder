package ui;

import data.model.Trip;
import data.model.WalkingRoute;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import data.model.WalkingRoute;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.CheckListView;

import org.controlsfx.control.SearchableComboBox;

/** The controller for the trip planner screen for creating or editing a trip */
public class TripPlannerController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripPlannerController.class);

    boolean editMode = false;
    Trip editedTrip;
    WalkingRoute selectedMapRoute;

    private final BooleanProperty formChanged = new SimpleBooleanProperty(false);

    @FXML private Label pointNameLabel;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextArea notesTextArea;
    @FXML private CheckListView<String> gearListView;
    @FXML private Button saveTripButton;
    @FXML private Button addGearButton;
    @FXML private Button removeGearButton;
    @FXML private Button resetFormButton;
    @FXML private TextField tripNameTxtField;
    @FXML private TextField addGearTxtField;
    @FXML private Label tripNameErrorLabel;
    @FXML private Label dateErrorLabel;
    @FXML private SearchableComboBox<MapPoint> trackSelectComboBox;

    public TripPlannerController(WalkingRoute mapRoute) {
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
            pointNameLabel.setText(String.valueOf(selectedMapRoute.getName()));
            trackSelectComboBox.setValue(selectedMapRoute);
        }

        // Populating searchable combobox with map points
        trackSelectComboBox.getItems().setAll(getDao().getWalkingRoutes(null));
        trackSelectComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(MapPoint point) {
                return point.getName();
            }

            @Override
            public MapPoint fromString(String name) {
                return (MapPoint) trackSelectComboBox.getItems().stream()
                        .filter(p -> p.getName().equalsIgnoreCase(name));
            }
        });

        addGearButton.setDisable(true);
        saveTripButton.setDisable(true);

        validName(tripNameTxtField);
        validDates(startDatePicker, endDatePicker);

        tripNameTxtField
                .textProperty()
                .addListener(
                        (obs, oldVal, newVal) -> {
                            validName(tripNameTxtField);
                            updateSaveButtonState();
                        });
        tripNameTxtField.textProperty().addListener((obs, oldVal, newVal) -> {
                            validName(tripNameTxtField);
                            updateSaveButtonState();
                        });

        startDatePicker
                .valueProperty()
                .addListener(
                        (obs, oldVal, newVal) -> {
                            validDates(startDatePicker, endDatePicker);
                            updateSaveButtonState();
                        });
        startDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
                            validDates(startDatePicker, endDatePicker);
                            updateSaveButtonState();
                        });

        endDatePicker
                .valueProperty()
                .addListener(
                        (obs, oldVal, newVal) -> {
                            validDates(startDatePicker, endDatePicker);
                            updateSaveButtonState();
                        });
        endDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
                            validDates(startDatePicker, endDatePicker);
                            updateSaveButtonState();
                        });

        disableButtonIfNoSelection(removeGearButton, gearListView);
        activateButtonIfText(addGearTxtField, addGearButton);

        if (editMode) {
            saveTripButton.setDisable(false);
            resetFormButton.disableProperty().bind(formChanged.not());

            bindFormChangedDetection();

            resetFormButton.setOnAction(
                    e -> {
                        loadTripIntoForm(editedTrip);
                        formChanged.set(false);
                    });
        } else {
            resetFormButton.setDisable(true);
        }

        gearListView
                .prefHeightProperty()
                .bind(
                        Bindings.size(gearListView.getItems())
                                .multiply(gearListView.getFixedCellSize())
                                .add(2));
        gearListView.prefHeightProperty().bind(Bindings.size(gearListView.getItems())
                                .multiply(gearListView.getFixedCellSize())
                                .add(2));

        trackSelectComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldPoint, newPoint) -> {
            if (newPoint == null) return;

            if (editMode) {
                editedTrip.setDestination(newPoint);
                formChanged.set(true);
            } else {
                selectedMapRoute = newPoint;
            }
            pointNameLabel.setText(newPoint.getName());
        });

    }

    /**
     * Attaches listeners to all user-editable fields in the trip form to detect changes
     */
    private void bindFormChangedDetection() {
        ChangeListener<Object> recheckListener =
                (obs, oldVal, newVal) -> formChanged.set(isFormChanged());

        pointNameLabel.textProperty().addListener(recheckListener);
        tripNameTxtField.textProperty().addListener(recheckListener);
        startDatePicker.valueProperty().addListener(recheckListener);
        endDatePicker.valueProperty().addListener(recheckListener);
        notesTextArea.textProperty().addListener(recheckListener);

        gearListView
                .getItems()
                .addListener((ListChangeListener<String>) c -> formChanged.set(isFormChanged()));
        gearListView
                .getCheckModel()
                .getCheckedIndices()
                .addListener(
                        (ListChangeListener<Integer>)
                                c -> {
                                    formChanged.set(isFormChanged());
                                });
    }

    /**
     * Compares the current state of the form to the original trip data.
     *
     * @return Boolean, True if a field of the form has been changed from the original trip, false otherwise
     */
    private boolean isFormChanged() {
        if (!pointNameLabel.getText().trim().equals(editedTrip.getDestination().getName())) {
            return true;
        }

        if (!tripNameTxtField.getText().trim().equals(editedTrip.getTripName())) {
            return true;
        }

        if (!Objects.equals(startDatePicker.getValue(), editedTrip.getStartDate())) {
            return true;
        }
        if (!Objects.equals(endDatePicker.getValue(), editedTrip.getEndDate())) {
            return true;
        }

        if (!notesTextArea.getText().equals(editedTrip.getNotes())) {
            return true;
        }

        Map<String, Boolean> currentGear = createGearMap(gearListView);
        Map<String, Boolean> originalGear = editedTrip.getGear();
        return !currentGear.equals(originalGear);
    }

    /**
     * Support function. Loads all the fields of the form with an existing trip being edited
     *
     * @param trip A pre-existing trip
     */
    private void loadTripIntoForm(Trip trip) {
        pointNameLabel.setText(trip.getDestination().getName());
        tripNameTxtField.setText(trip.getTripName());
        startDatePicker.setValue(trip.getStartDate());
        endDatePicker.setValue(trip.getEndDate());
        notesTextArea.setText(trip.getNotes());

        trackSelectComboBox.setValue(trip.getDestination());
        Map<String, Boolean> gear = trip.getGear();
        fillGearTable(gearListView, gear);
    }

    /**
     * Disables an FXML button passed to it given an element is selected in a listview
     *
     * @param button An FXML button
     * @param checkListView An FXML checkListView
     */
    private void disableButtonIfNoSelection(Button button, CheckListView<?> checkListView) {
        button.disableProperty()
                .bind(checkListView.getSelectionModel().selectedItemProperty().isNull());
    }

    /**
     * Activates button if text is present in the textField passed into the function
     *
     * @param button An FXML button
     * @param textField An FXML textField holding a gear item
     */
    private void activateButtonIfText(TextField textField, Button button) {
        textField
                .textProperty()
                .addListener(
                        (obs, oldText, newText) -> button.setDisable(newText.trim().isEmpty()));
    }

    /**
     * Support function updates the status of the save button
     * depending on the validity of the current form
     */
    private void updateSaveButtonState() {
        saveTripButton.setDisable(!isFormValid());
    }

    /**
     * Validates the name of a trip, ensuring a name exists
     *
     * @param textField A FXML textField with the trip name
     * @return Boolean, true if name is valid, false otherwise
     */
    private boolean validName(TextField textField) {
        if (textField.getText().trim().isEmpty()) {
            textField.setStyle("-fx-text-box-border: red;");
            tripNameErrorLabel.setText("Name cannot be empty");
            tripNameErrorLabel.setStyle("-fx-text-fill: red;");
            return false;
        } else {
            textField.setStyle("-fx-text-box-border: green;");
            tripNameErrorLabel.setText("Valid name");
            tripNameErrorLabel.setStyle("-fx-text-fill: green;");
            return true;
        }
    }

    /**
     * Validates the dates chosen by the user, ensuring they are not inconsistent
     * e.g. start end is not after end date and vice versa
     *
     * @param startDatePicker FXML element with start date
     * @param endDatePicker FXML element with end date
     * @return Boolean, true if dates are valid, false otherwise
     */
    private boolean validDates(DatePicker startDatePicker, DatePicker endDatePicker) {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();

        boolean isValid = start != null && end != null && !end.isBefore(start);

        if (isValid) {
            startDatePicker.getEditor().setStyle("-fx-border-color: green;");
            endDatePicker.getEditor().setStyle("-fx-border-color: green;");
            dateErrorLabel.setText("Valid dates");
            dateErrorLabel.setStyle("-fx-text-fill: green;");
        } else {
            if (start == null && end == null) {
                dateErrorLabel.setText("Both dates are required");
                startDatePicker.getEditor().setStyle("-fx-border-color: red;");
                endDatePicker.getEditor().setStyle("-fx-border-color: red;");
            } else if (start == null) {
                dateErrorLabel.setText("Start date cannot be empty");
                startDatePicker.getEditor().setStyle("-fx-border-color: red;");
                endDatePicker.getEditor().setStyle("-fx-border-color: green;");
            } else if (end == null) {
                dateErrorLabel.setText("End date cannot be empty");
                startDatePicker.getEditor().setStyle("-fx-border-color: green;");
                endDatePicker.getEditor().setStyle("-fx-border-color: red;");
            } else if (end.isBefore(start)) {
                dateErrorLabel.setText("End date cannot be before start date");
                startDatePicker.getEditor().setStyle("-fx-border-color: red;");
                endDatePicker.getEditor().setStyle("-fx-border-color: red;");
            }
            dateErrorLabel.setStyle("-fx-text-fill: red;");
        }

        return isValid;
    }

    /**
     * support function creates a map where each entry corresponds with a row in a listview
     *
     * @param gearList CheckListView with checkbox bool and string item
     * @return Map<String, Boolean> of gear and its state (checked/unchecked)
     */
    private Map<String, Boolean> createGearMap(CheckListView<String> gearList) {
        Map<String, Boolean> gearState = new HashMap<>();
        for (String item : gearList.getItems()) {
            boolean checked = gearList.getCheckModel().isChecked(item);
            gearState.put(item, checked);
        }
        return gearState;
    }

    @FXML
    private void handleButtonSave() {
        if (!isFormValid()) {
            return;
        }

        String tripName = tripNameTxtField.getText().trim();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        String description = notesTextArea.getText();
        Map<String, Boolean> gearList = createGearMap(gearListView);

        if (editMode) {
            getNavigationManager()
                    .getTripDao()
                    .update(editedTrip)
                    .tripName(tripName)
                    .startDate(startDate)
                    .endDate(endDate)
                    .notes(description)
                    .gear(gearList)
                    .build();
        } else {
            getNavigationManager()
                    .setScreen(
                            new TripPlannerController(
                                    getNavigationManager()
                                            .getTripDao()
                                            .create()
                                            .tripName(tripName)
                                            .startDate(startDate)
                                            .endDate(endDate)
                                            .destination(selectedMapRoute)
                                            .notes(description)
                                            .gear(gearList)
                                            .build()));
        }
        formChanged.set(false);
        successPopup(tripName);
    }

    @FXML
    private void handleButtonClear() {
        clearFields();
    }

    /**
     * Support function used to validate the primary form
     *
     * @return Boolean, true if valid, false otherwise
     */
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

    /**
     * Handles the deletion of items from a checkListView
     *
     * @param checkListView The FXML element holding the gear and status
     */
    private void handleRemoveItem(CheckListView<String> checkListView) {
        Map<String, Boolean> gearStateBeforeDelete = createGearMap(checkListView);

        String selected = checkListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            checkListView.getItems().remove(selected);
            gearStateBeforeDelete.remove(selected);
        }

        fillGearTable(checkListView, gearStateBeforeDelete);
    }

    /**
     * Support method to Fill gear checkListView using a map of a gear list
     *
     * @param checkListView An FXML checkListView holding the status, string of each gear item
     * @param gearList A Map<String, Boolean> where each entry is a gear item with its status in the gear list
     */
    private void fillGearTable(CheckListView<String> checkListView, Map<String, Boolean> gearList) {
        checkListView.getItems().setAll(gearList.keySet());
        gearList.forEach(
                (item, checked) -> {
                    if (checked) {
                        checkListView.getCheckModel().check(item);
                    } else {
                        checkListView.getCheckModel().clearCheck(item);
                    }
                });
    }

    /**
     * Handles the addition of new items a listview
     *
     * @param textField The user inputted name of the item as a string
     * @param checkListView The checkBoxListView
     */
    private void handleAddItem(TextField textField, CheckListView<String> checkListView) {
        String text = textField.getText().trim();
        text = text.substring(0, 1).toUpperCase() + text.substring(1);
        if (!text.isEmpty()) {
            checkListView.getItems().add(text);
            textField.clear();
        }
    }

    /**
     * Clears all FXML fields on the form
     */
    private void clearFields() {
        tripNameTxtField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);

        notesTextArea.clear();
        addGearTxtField.clear();

        gearListView.getItems().clear();

        notesTextArea.clear();
        saveTripButton.setDisable(true);
        addGearButton.setDisable(true);
    }

    /**
     * A success pop-up to notify the user that their trip has been successfully saved
     *
     * @param tripName The users chosen name for the trip
     */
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
