package ui;

import data.model.Trip;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ui.components.TripCardController;
import ui.utils.DebounceChangeListener;

/** The controller for the my trips screen, where all trips are listed */
public class TripsController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripsController.class);

    @FXML private VBox myTripsCardContainer;
    @FXML private TextField filterTripsTextField;
    @FXML private ChoiceBox<String> filterTripsChoiceBox;
    @FXML private Label userNotifLabel;

    // Constants
    private final String NONE = "None";
    private final String NAME_AZ = "Name (A-Z)";
    private final String NAME_ZA = "Name (Z-A)";
    private final String DATE_NEWEST = "Date (Newest First)";
    private final String DATE_OLDEST = "Date (Oldest First)";

    // spotless:off
    @FXML
    public void initialize() {
        filterTripsChoiceBox.setItems(
                FXCollections.observableList(List.of(
                        NONE,
                        NAME_AZ,
                        NAME_ZA,
                        DATE_NEWEST,
                        DATE_OLDEST
                ))
        );
        filterTripsChoiceBox.getSelectionModel().selectFirst();

        filterTripsTextField.textProperty().addListener(new DebounceChangeListener<String>() {
            @Override
            public void onChanged(String value) {
                    applySearchAndFilter();
                }
        });

        // Listener for searching
        filterTripsTextField
                .textProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            applySearchAndFilter();
                        });

        filterTripsChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
             applySearchAndFilter();
        });
        // Listener for sorting
        filterTripsChoiceBox
                .getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            applySearchAndFilter();
                        });

        // Listener for empty trip page
        myTripsCardContainer.getChildren().addListener((ListChangeListener<Node>) change -> {
            toggleEmptyLabel();
        });

        List<Trip> trips = getDao().getTrips();
        loadTripCards(trips);
        toggleEmptyLabel();
        loadTripCards(getNavigationManager().getTripDao().getAll());
    }

    // spotless:on

    /**
     * Loads trip cards into myTripsCardContainer scroll pane
     *
     * @param trips A list of trip objects
     */
    public void loadTripCards(List<Trip> trips) {
        myTripsCardContainer.getChildren().clear();

        for (Trip trip : trips) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/tripCard.fxml"));
                VBox card = loader.load();

                TripCardController controller = loader.getController();
                controller.setDao(getNavigationManager().getTripDao());
                controller.setNavigationManager(this.getNavigationManager());
                controller.setCard(trip, myTripsCardContainer, card);

                myTripsCardContainer.getChildren().add(card);
            } catch (IOException e) {
                logger.error(e);
            }
        }
    }

    // spotless:off
    /**
     * Applies the search and sorting filters on the list of list cards.
     * A filtered list is constructed using the textField, if no search
     * is made allTrips == filteredTrips. User can then apply sorting
     */
    private void applySearchAndFilter() {
        String searchText = filterTripsTextField.getText().toLowerCase().trim();
        String selectedFilter = filterTripsChoiceBox.getValue();

        List<Trip> allTrips = getNavigationManager().getTripDao().getAll();

        List<Trip> filteredTrips =
                allTrips.stream()
                        .filter(
                                trip ->
                                        trip.getTripName() != null
                                                && trip.getTripName()
                                                        .toLowerCase()
                                                        .contains(searchText))
                        .collect(Collectors.toList());

        switch (selectedFilter) {
            case NAME_AZ ->
                    filteredTrips.sort(
                            Comparator.comparing(Trip::getTripName, String.CASE_INSENSITIVE_ORDER));
            case NAME_ZA ->
                    filteredTrips.sort(
                            Comparator.comparing(Trip::getTripName, String.CASE_INSENSITIVE_ORDER)
                                    .reversed());
            case DATE_NEWEST ->
                    filteredTrips.sort(Comparator.comparing(Trip::getStartDate).reversed());
            case DATE_OLDEST -> filteredTrips.sort(Comparator.comparing(Trip::getStartDate));
        }

        if (allTrips.isEmpty()) {
            toggleEmptyLabel();
            return;
        } else if (filteredTrips.isEmpty()) {
            userNotifLabel.setText("No trips found");
            userNotifLabel.setVisible(true);
        } else {
            userNotifLabel.setVisible(false);
        }

        loadTripCards(filteredTrips);
    }
    // spotless:on

    private void toggleEmptyLabel() {
        List<Trip> allTrips = getDao().getTrips();
        if (allTrips.isEmpty()) {
            userNotifLabel.setText("Nothing to show — Create a trip to get started");
            userNotifLabel.setVisible(true);
        }
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/trips.fxml";
    }

    @Override
    public String getTitle() {
        return "My Trips";
    }

    @Override
    public Screen getScreenId() {
        return Screen.TRIPS;
    }
}
