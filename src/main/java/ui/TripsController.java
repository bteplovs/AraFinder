package ui;

import data.Dao;
import data.SimpleDao;
import data.Trip;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class TripsController extends ScreenController {

    // TODO: add filter parameters based on:
    // Upcoming trips (start date after today)
    // past trips (end date is before today)
    // trips within range
    // This year / last year / next 30 days

    private static final Logger logger = LogManager.getLogger(TripsController.class);

    private Trip selectedTrip;

    @FXML private VBox myTripsCardContainer;
    @FXML private Button editTripButton;
    @FXML private Button deleteTripButton;
    @FXML private Button exportTripButton;
    @FXML private TextField myTripsSearchBar;

    @FXML
    public void initialize() {
        // TODO: DAO has all saved trips so load all trips into the form
        // Dao tripDao = new Dao();
        // loadTripCards(tripDao.getTrips());

        ObservableList<Trip> trips = FXCollections.observableArrayList(
                new Trip(
                        1,
                        "Team 2's Trip",
                        LocalDate.of(2026, 10, 10),
                        LocalDate.of(2026, 10, 15),
                        null,
                        null,
                        1.0f,
                        0.0f,
                        null),
                new Trip(
                        1,
                        "Bogdan's Trip",
                        LocalDate.of(2024, 10, 14),
                        LocalDate.of(2024, 11, 15),
                        null,
                        null,
                        1.0f,
                        0.0f,
                        null),
                new Trip(
                        1,
                        "Trip up Rapaki",
                        LocalDate.of(2025, 9, 2),
                        LocalDate.of(2025, 9, 7),
                        null,
                        null,
                        1.0f,
                        0.0f,
                        null),
                new Trip(
                        1,
                        "Ryde falls",
                        LocalDate.of(2025, 10, 1),
                        LocalDate.of(2025, 10, 2),
                        null,
                        null,
                        1.0f,
                        0.0f,
                        null)
        );

        loadTripCards(trips);
    }

    public void loadTripCards(List<Trip> trips) {
        myTripsCardContainer.getChildren().clear();

        for (Trip trip : trips) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/tripCard.fxml"));
                Region card = loader.load();

                TripCardController controller = loader.getController();
                controller.setData(trip, this);

                myTripsCardContainer.getChildren().add(card);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    @FXML
    private void handleButtonEdit() {
        // TODO: requires knowing what data item was selected, and sending user with the trip to the edit screen!
        System.out.println("Edit button clicked");
    }

    @FXML
    private void handleButtonDelete() {
        // TODO: Handle Delete in DOA, requires knowing what data item was selected
        System.out.println("Delete button clicked");
    }

    @FXML
    private void handleButtonExport() {
        // TODO: look at iText or apache PDFBox , BASIC!
        System.out.println("Export button clicked");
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

    public Trip getSelectedTrip() { return selectedTrip; }
    public void setSelectedTrip(Trip trip) { this.selectedTrip = trip; }

}
