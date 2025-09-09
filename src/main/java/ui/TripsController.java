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

    @FXML
    public void initialize() {

        ObservableList<Trip> trips = FXCollections.observableArrayList();
        int numberOfTrips = 20;
        int id = 1;

        for (int i = 0; i < numberOfTrips; i++) {
            trips.add(new Trip(
                    id,
                    "Trip " + id,
                    LocalDate.of(2025, 1, 1).plusDays(i),
                    LocalDate.of(2025, 1, 1).plusDays(i + 5),
                    null,
                    null,
                    1.0f,
                    0.0f,
                    null
            ));
            id++;
        }

        for (Trip trip : trips) {
            getDao().saveTrip(trip);
        }

        loadTripCards(getDao().getTrips());
    }

    public void loadTripCards(List<Trip> trips) {
        myTripsCardContainer.getChildren().clear(); // Clears scroll pane of elemets

        for (Trip trip : trips) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/tripCard.fxml"));
                VBox card = loader.load();

                TripCardController controller = loader.getController();
                controller.setDao(this.getDao());
                controller.setCard(trip, myTripsCardContainer, card);

                myTripsCardContainer.getChildren().add(card);
            } catch (IOException e) {
                e.printStackTrace();
            }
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
