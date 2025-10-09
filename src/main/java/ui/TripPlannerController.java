package ui;

import com.dlsc.gemsfx.daterange.DateRange;
import com.dlsc.gemsfx.daterange.DateRangePicker;
import com.dlsc.gemsfx.daterange.DateRangePreset;
import com.dlsc.gemsfx.daterange.DateRangeView;
import data.model.MapPoint;
import data.model.Trip;
import data.model.WalkingRoute;

import java.time.LocalDate;

import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.CheckListView;
import org.controlsfx.control.SearchableComboBox;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import service.GearListHelper;
import service.WeekendHelper;
import ui.utils.TripFormValidator;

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
    private TripFormValidator validator;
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
        validator = new TripFormValidator(tripNameErrorLabel);
        gearHelper = new GearListHelper(gearListView);

        setupUIBindings();
        setupListeners();
        populateRoutes();
        loadFormData();
        initDateRangePicker();

        updateSaveButtonState();
    }

    private void setupUIBindings() {
        gearListView.setFixedCellSize(50);
        gearListView.prefHeightProperty().bind(
                Bindings.size(gearListView.getItems())
                        .multiply(gearListView.getFixedCellSize())
                        .add(2)
        );

        gearListView.setCellFactory(listView -> new ListCell<>() {
            private final CheckBox checkBox = new CheckBox();
            private final Label textLabel = new Label();
            private final Button deleteButton = new Button();
            private final StackPane deleteWrapper = new StackPane();
            private final BorderPane container = new BorderPane();

            {
                FontIcon deleteIcon = new FontIcon(FontAwesomeSolid.TIMES);
                deleteIcon.setIconSize(12);
                deleteButton.setGraphic(deleteIcon);
                deleteButton.setStyle("-fx-background-color: transparent; -fx-padding: 2;");
                deleteButton.setFocusTraversable(true);

                deleteButton.setOnAction(event -> {
                    String item = getItem();
                    if (item != null) {
                        gearHelper.handleRemoveItem(gearListView, item);
                    }
                });

                HBox leftBox = new HBox(5, checkBox, textLabel);
                leftBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                deleteWrapper.getChildren().add(deleteButton);
                StackPane.setAlignment(deleteButton, javafx.geometry.Pos.CENTER_RIGHT);
                deleteWrapper.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

                container.setLeft(leftBox);
                container.setRight(deleteWrapper);
                BorderPane.setAlignment(deleteWrapper, javafx.geometry.Pos.BOTTOM_RIGHT);
                container.setPadding(new Insets(5));
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    checkBox.selectedProperty().unbind();
                    checkBox.selectedProperty().bindBidirectional(gearListView.getItemBooleanProperty(item));
                    checkBox.selectedProperty().addListener((obs, oldVal, newVal) -> formChanged.set(true));
                    textLabel.setText(item);
                    setGraphic(container);
                }
            }
        });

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
                            validator.validateName(tripNameTxtField);
                            updateSaveButtonState();
                        });

        dateRangePicker
                .valueProperty()
                .addListener((obs, oldVal, newVal) -> updateSaveButtonState());

        // Detect form changes
        formChanged.addListener((obs, oldVal, newVal) -> resetFormButton.setDisable(!newVal));
        tripNameTxtField.textProperty().addListener((obs, oldVal, newVal) -> formChanged.set(true));
        dateRangePicker.valueProperty().addListener((obs, oldVal, newVal) -> formChanged.set(true));
        notesTextArea.textProperty().addListener((obs, oldVal, newVal) -> formChanged.set(true));
        gearListView
                .getItems()
                .addListener((ListChangeListener<String>) c -> formChanged.set(true));
        trackSelectComboBox
                .getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (obs, old, newPoint) -> {
                            if (newPoint != null) {
                                selectedRoute = (WalkingRoute) newPoint;
                                pointNameLabel.setText(newPoint.getName());
                                formChanged.set(true);
                            }
                        });
    }

    /**
     * Support function. Populates the SearchableComboBox with all walking route objects as strings
     *
     */
    private void populateRoutes() {
        trackSelectComboBox.getItems().setAll(getDao().getWalkingRoutes(null));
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
            resetFormButton.setDisable(false);
        }
    }

    @FXML
    private void handleButtonSave() {
        if (!validator.isFormValid(tripNameTxtField)) return;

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
    }

    @FXML private void handleAddGear() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/gearItemForm.fxml"));
            javafx.scene.Parent root = loader.load();
            GearItemFormController controller = loader.getController();

            Stage popupStage = new Stage();
            popupStage.setTitle("Add Gear Item");
            popupStage.setScene(new javafx.scene.Scene(root));
            popupStage.initOwner(saveTripButton.getScene().getWindow());
            popupStage.setResizable(false);
            popupStage.showAndWait();

            String newItem = controller.getResult();
            if (newItem != null) {
                gearHelper.addItem(newItem);
            }

        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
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
    }

    /**
     * updates the save button between active/inactive depending on the filled in fields
     */
    private void updateSaveButtonState() {
        saveTripButton.setDisable(!validator.isFormValid(tripNameTxtField));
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
