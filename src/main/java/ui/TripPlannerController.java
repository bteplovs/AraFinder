package ui;

import com.dlsc.gemsfx.daterange.DateRange;
import com.dlsc.gemsfx.daterange.DateRangePicker;
import com.dlsc.gemsfx.daterange.DateRangePreset;
import com.dlsc.gemsfx.daterange.DateRangeView;
import data.model.MapPoint;
import data.model.Trip;
import data.model.WalkingRoute;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.StringConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.CheckListView;
import org.controlsfx.control.SearchableComboBox;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import ui.utils.GearListHelper;
import ui.utils.TripFormValidator;
import ui.utils.WeekendHelper;

/**
 * Controller for creating or editing trips in the Trip Planner screen.
 * Handles UI logic and delegates validation, data binding, and gear management
 * to helper classes.
 */
public class TripPlannerController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripPlannerController.class);

    private boolean editMode;
    private Trip editedTrip;
    private WalkingRoute selectedRoute;

    private final BooleanProperty formChanged = new SimpleBooleanProperty(false);
    private TripFormValidator validatorTrip;
    private GearListHelper gearHelper;

    @FXML private Label pointNameLabel;
    @FXML private DateRangePicker dateRangePicker;
    @FXML private TextArea notesTextArea;
    @FXML private Button saveTripButton;
    @FXML private Button resetFormButton;
    @FXML private TextField tripNameTxtField;
    @FXML private Label tripNameErrorLabel;
    @FXML private SearchableComboBox<MapPoint> trackSelectComboBox;
    @FXML private CheckListView<String> gearListView;
    @FXML private TextField addGearTxtField;
    @FXML private Button addGearButton;
    @FXML private Label gearErrorLabel;

    public TripPlannerController(WalkingRoute route) {
        this.selectedRoute = route;
    }

    public TripPlannerController(Trip trip) {
        this.editMode = true;
        this.editedTrip = trip;
        this.selectedRoute = trip.getDestination();
    }

    @FXML
    private void initialize() {
        validatorTrip = new TripFormValidator(tripNameErrorLabel);
        gearHelper = new GearListHelper(gearListView);

        setupUIBindings();
        setupListeners();
        populateRoutes();
        loadFormData();
        initDateRangePicker();

        updateSaveButtonState();

        activateButtonIfValid(addGearTxtField, addGearButton);
        addGearButton.setDisable(true);
        gearErrorLabel.setVisible(false);
        gearErrorLabel.setStyle("-fx-text-fill: red;");
    }

    /**
     * Support function. Activates button based on emptiness or uniqueness
     *
     * @param textField A textfield loaded with the validation outcome
     * @param button A button which is activated/deactivated based on outcome of comparison
     */
    private void activateButtonIfValid(TextField textField, Button button) {
        textField
                .textProperty()
                .addListener(
                        (obs, oldText, newText) -> {
                            String trimmed = newText.trim();

                            boolean isEmpty = trimmed.isEmpty();
                            boolean isDuplicate =
                                    gearListView.getItems().stream()
                                            .anyMatch(s -> s.equalsIgnoreCase(trimmed));

                            if (isEmpty) {
                                gearErrorLabel.setVisible(false);
                                button.setDisable(true);
                            } else if (isDuplicate) {
                                gearErrorLabel.setText("This item already exists.");
                                gearErrorLabel.setVisible(true);
                                button.setDisable(true);
                            } else {
                                gearErrorLabel.setText("");
                                gearErrorLabel.setVisible(false);
                                button.setDisable(false);
                            }
                        });
    }

    /**
     * Binds the gearListView with custom cells and dynamically resizes the table based on the amount of items
     *
     *
     */
    private void setupUIBindings() {
        gearListView.setFixedCellSize(40);
        gearListView
                .prefHeightProperty()
                .bind(
                        Bindings.size(gearListView.getItems())
                                .multiply(gearListView.getFixedCellSize())
                                .add(4));

        gearListView.setCellFactory(
                listView ->
                        new ListCell<>() {
                            private final CheckBox checkBox = new CheckBox();
                            private final Label textLabel = new Label();
                            private final Button deleteButton = new Button();
                            private final StackPane deleteWrapper = new StackPane();
                            private final BorderPane container = new BorderPane();
                            private BooleanProperty oldBooleanProperty;
                            private ChangeListener<Boolean> checkBoxListener;

                            {
                                FontIcon deleteIcon = new FontIcon(FontAwesomeSolid.TIMES);
                                deleteIcon.setIconSize(12);
                                deleteButton.setGraphic(deleteIcon);
                                deleteButton.setStyle(
                                        "-fx-background-color: transparent; -fx-padding: 2;");
                                deleteButton.setFocusTraversable(true);

                                deleteButton.setOnAction(
                                        event -> {
                                            String item = getItem();
                                            if (item != null) {
                                                gearHelper.handleRemoveItem(gearListView, item);
                                            }
                                        });

                                HBox leftBox = new HBox(5, checkBox, textLabel);
                                leftBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                                deleteWrapper.getChildren().add(deleteButton);
                                StackPane.setAlignment(
                                        deleteButton, javafx.geometry.Pos.CENTER_RIGHT);
                                deleteWrapper.setMinSize(
                                        Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

                                container.setLeft(leftBox);
                                container.setRight(deleteWrapper);
                                BorderPane.setAlignment(
                                        deleteWrapper, javafx.geometry.Pos.BOTTOM_RIGHT);
                                container.setPadding(new Insets(5));
                            }

                            @Override
                            protected void updateItem(String item, boolean empty) {
                                super.updateItem(item, empty);

                                if (oldBooleanProperty != null && checkBoxListener != null) {
                                    oldBooleanProperty.removeListener(checkBoxListener);
                                    checkBox.selectedProperty()
                                            .unbindBidirectional(oldBooleanProperty);
                                    oldBooleanProperty = null;
                                    checkBoxListener = null;
                                }

                                if (empty || item == null) {
                                    setGraphic(null);
                                } else {
                                    textLabel.setText(item);

                                    BooleanProperty newBooleanProperty =
                                            gearListView.getItemBooleanProperty(item);
                                    checkBox.selectedProperty()
                                            .bindBidirectional(newBooleanProperty);

                                    checkBoxListener =
                                            (obs, oldVal, newVal) ->
                                                    formChanged.set(isFormChanged());
                                    newBooleanProperty.addListener(checkBoxListener);

                                    oldBooleanProperty = newBooleanProperty;

                                    setGraphic(container);
                                }
                            }
                        });
    }

    /**
     * Compares the current state of the form to the original trip data.
     *
     * @return Boolean, True if a field of the form has been changed from the original trip, false otherwise
     */
    private boolean isFormChanged() {

        DateRange range = dateRangePicker.getValue();

        if (!editMode || editedTrip == null) {
            boolean hasName = !tripNameTxtField.getText().trim().isEmpty();
            boolean hasNotes = !notesTextArea.getText().trim().isEmpty();
            boolean hasDates =
                    range != null
                            && (!range.getStartDate().equals(LocalDate.now())
                                    || !range.getEndDate().equals(LocalDate.now()));
            boolean hasGear = !gearListView.getItems().isEmpty();

            return hasName || hasNotes || hasDates || hasGear;
        }

        if (!tripNameTxtField.getText().trim().equals(editedTrip.getTripName())) {
            return true;
        }

        if (!pointNameLabel.getText().trim().equals(editedTrip.getDestination().getName())) {
            return true;
        }

        if (!Objects.equals(range.getStartDate(), editedTrip.getStartDate())) {
            return true;
        }
        if (!Objects.equals(range.getEndDate(), editedTrip.getEndDate())) {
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

    /**
     * Initializes the DateRangePicker with preset options for the user
     *
     */
    private void initDateRangePicker() {
        DateRangeView view = dateRangePicker.getDateRangeView();
        view.getPresets()
                .setAll(
                        new DateRangePreset("Today", () -> new DateRange("Today", LocalDate.now())),
                        new DateRangePreset(
                                "Tomorrow",
                                () -> new DateRange("Tomorrow", LocalDate.now().plusDays(1))),
                        new DateRangePreset(
                                "Weekend",
                                () ->
                                        new DateRange(
                                                "Weekend",
                                                WeekendHelper.getNextSaturday(LocalDate.now()),
                                                WeekendHelper.getNextSunday(LocalDate.now()))));
    }

    /**
     * Initializes listeners for validation and clearing to all user-editable fields in the trip form
     *
     */
    private void setupListeners() {
        // Validate trip name and date range
        tripNameTxtField
                .textProperty()
                .addListener(
                        (obs, oldVal, newVal) -> {
                            validatorTrip.validateName(tripNameTxtField);
                            updateSaveButtonState();
                        });

        dateRangePicker
                .valueProperty()
                .addListener((obs, oldVal, newVal) -> updateSaveButtonState());
        formChanged.addListener((obs, oldVal, newVal) -> resetFormButton.setDisable(!newVal));
        tripNameTxtField
                .textProperty()
                .addListener((obs, oldVal, newVal) -> formChanged.set(isFormChanged()));
        dateRangePicker
                .valueProperty()
                .addListener((obs, oldVal, newVal) -> formChanged.set(isFormChanged()));
        notesTextArea
                .textProperty()
                .addListener((obs, oldVal, newVal) -> formChanged.set(isFormChanged()));
        gearListView
                .getItems()
                .addListener((ListChangeListener<String>) c -> formChanged.set(isFormChanged()));
        trackSelectComboBox
                .getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (obs, old, newPoint) -> {
                            if (newPoint != null) {
                                selectedRoute = (WalkingRoute) newPoint;
                                pointNameLabel.setText(newPoint.getName());
                                formChanged.set(isFormChanged());
                            }
                        });
    }

    /**
     * Support function. Populates the SearchableComboBox with all walking route objects as strings
     *
     */
    private void populateRoutes() {
        trackSelectComboBox.getItems().setAll(getNavigationManager().getWalkingRouteDao().getAll());
        trackSelectComboBox.setConverter(
                new StringConverter<>() {
                    @Override
                    public String toString(MapPoint point) {
                        return point == null ? "" : point.getName();
                    }

                    @Override
                    public MapPoint fromString(String name) {
                        return trackSelectComboBox.getItems().stream()
                                .filter(p -> p.getName().equalsIgnoreCase(name))
                                .findFirst()
                                .orElse(null);
                    }
                });
    }

    /**
     * Fills fields of the form depending on state of form
     *
     */
    private void loadFormData() {
        if (editMode && editedTrip != null) {
            fillFormFromTrip(editedTrip);
            formChanged.set(false);
        } else {
            pointNameLabel.setText(selectedRoute.getName());
            trackSelectComboBox.setValue(selectedRoute);
            dateRangePicker.setValue(
                    new DateRange("Select trip dates", LocalDate.now(), LocalDate.now()));
        }
        resetFormButton.setDisable(true);
    }

    @FXML
    private void handleButtonSave() {
        if (!validatorTrip.isFormValid(tripNameTxtField)) return;

        if (editMode) {
            updateTripFromForm(editedTrip);
        } else {
            getNavigationManager().setScreen(new TripPlannerController(buildTripFromForm()));
        }

        successPopup(tripNameTxtField.getText());
        formChanged.set(false);
    }

    @FXML
    private void handleButtonClear() {
        clearForm();
    }

    @FXML
    private void handleButtonReset() {
        if (editMode && editedTrip != null) {
            fillFormFromTrip(editedTrip);
        } else {
            clearForm();
            pointNameLabel.setText(selectedRoute.getName());
            trackSelectComboBox.setValue(selectedRoute);
        }
        formChanged.set(false);
        addGearTxtField.setText("");
    }

    @FXML
    private void handleAddGear() {
        gearHelper.handleAddItem(addGearTxtField, gearListView);
        gearErrorLabel.setText("");
        gearErrorLabel.setVisible(false);
    }

    /**
     * Builds a new trip object from the fields of the form
     *
     * @return A new trip
     */
    private Trip buildTripFromForm() {
        DateRange range = dateRangePicker.getValue();
        return getNavigationManager()
                .getTripDao()
                .create()
                .tripName(tripNameTxtField.getText().trim())
                .startDate(range.getStartDate())
                .endDate(range.getEndDate())
                .destination(selectedRoute)
                .notes(notesTextArea.getText())
                .gear(gearHelper.toMap())
                .build();
    }

    /**
     * Updates an already existing trip from the fields of the form
     *
     * @param trip takes an already existing form
     */
    private void updateTripFromForm(Trip trip) {
        DateRange range = dateRangePicker.getValue();
        editedTrip =
                getNavigationManager()
                        .getTripDao()
                        .update(trip)
                        .tripName(tripNameTxtField.getText().trim())
                        .startDate(range.getStartDate())
                        .endDate(range.getEndDate())
                        .destination(selectedRoute)
                        .notes(notesTextArea.getText())
                        .gear(gearHelper.toMap())
                        .build();
    }

    /**
     * Fills the form from a trip passed into it
     *
     * @param trip An already existing trip
     */
    private void fillFormFromTrip(Trip trip) {
        tripNameTxtField.setText(trip.getTripName());
        dateRangePicker.setValue(
                new DateRange("Trip Dates", trip.getStartDate(), trip.getEndDate()));
        notesTextArea.setText(trip.getNotes());
        trackSelectComboBox.setValue(trip.getDestination());
        gearHelper.fillFromMap(trip.getGear());
        saveTripButton.setText("Update");
    }

    /**
     * Clears all fields of the form
     */
    private void clearForm() {
        tripNameTxtField.clear();
        dateRangePicker.setValue(
                new DateRange("Select trip dates", LocalDate.now(), LocalDate.now()));
        notesTextArea.clear();
        gearListView.getItems().clear();
        saveTripButton.setDisable(true);
        addGearTxtField.setText("");
        gearErrorLabel.setVisible(false);
    }

    /**
     * updates the save button between active/inactive depending on the filled in fields
     */
    private void updateSaveButtonState() {
        saveTripButton.setDisable(!validatorTrip.isFormValid(tripNameTxtField));
    }

    /**
     * Creates popup informing user of save success
     *
     * @param tripName The name of the users trip
     */
    private void successPopup(String tripName) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Trip Saved");
        alert.setHeaderText(null);
        alert.setContentText(tripName + " has been successfully saved!");
        alert.showAndWait();
    }

    @FXML
    public void goBackAction() {
        getNavigationManager().navigateToPreviousScreen();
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
