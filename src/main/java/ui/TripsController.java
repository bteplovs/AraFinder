package ui;

import data.Dao;
import data.SimpleDao;
import data.Trip;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ListView;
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


    @FXML
    private VBox myTripsCardContainer;

    @FXML
    public void initialize() {
        // Dao tripDao = new Dao();
        // loadTripCards(tripDao.getTrips());

        ObservableList<Trip> trips = FXCollections.observableArrayList(
                new Trip("Greece", LocalDate.of(2025, 10, 10), LocalDate.of(2025, 10, 15), "5 Days", null),
                new Trip("Italy", LocalDate.of(2025, 10, 10), LocalDate.of(2025, 10, 15), "5 Days", null),
                new Trip("Argentina", LocalDate.of(2025, 10, 10), LocalDate.of(2025, 10, 15), "5 Days", null),
                new Trip("Greece", LocalDate.of(2025, 10, 10), LocalDate.of(2025, 10, 15), "5 Days", null),
                new Trip("Italy", LocalDate.of(2025, 10, 10), LocalDate.of(2025, 10, 15), "5 Days", null),
                new Trip("Argentina", LocalDate.of(2025, 10, 10), LocalDate.of(2025, 10, 15), "5 Days", null)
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
                controller.setData(
                        trip.getTripName(),
                        trip.getEndDate(),
                        trip.getStartDate()
                );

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
        // TODO: look at itext or apache PDFBox , BASIC!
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
}
