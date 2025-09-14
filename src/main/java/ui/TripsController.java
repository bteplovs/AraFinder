package ui;

import data.Trip;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TripsController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(TripsController.class);

    @FXML private VBox myTripsCardContainer;
    @FXML private TextField filterTripsTextField;
    @FXML private ChoiceBox<String> filterTripsChoiceBox;

    @FXML
    public void initialize() {
        filterTripsChoiceBox.setItems(
                FXCollections.observableList(List.of(
                        "None",
                        "Name (A-Z)",
                        "Name (Z-A)",
                        "Date (Newest First)",
                        "Date (Oldest First)"
                ))
        );
        filterTripsChoiceBox.getSelectionModel().selectFirst();

        filterTripsTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            applySearchAndFilter();
        });

        filterTripsChoiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            applySearchAndFilter();
        });

        loadTripCards(getDao().getTrips());

    }

    public void loadTripCards(List<Trip> trips) {
        myTripsCardContainer.getChildren().clear();

        for (Trip trip : trips) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/tripCard.fxml"));
                VBox card = loader.load();

                TripCardController controller = loader.getController();
                controller.setDao(this.getDao());
                controller.setNavigationManager(this.getNavigationManager());
                controller.setCard(trip, myTripsCardContainer, card);

                myTripsCardContainer.getChildren().add(card);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void applySearchAndFilter() {
        String searchText = filterTripsTextField.getText().toLowerCase().trim();
        String selectedFilter = filterTripsChoiceBox.getValue();

        List<Trip> allTrips = getDao().getTrips();

        List<Trip> filteredTrips = allTrips.stream()
                .filter(trip -> trip.getTripName() != null && trip.getTripName().toLowerCase().contains(searchText))
                .collect(Collectors.toList());

        switch (selectedFilter) {
            case "Name (A-Z)" -> filteredTrips.sort(Comparator.comparing(Trip::getTripName, String.CASE_INSENSITIVE_ORDER));
            case "Name (Z-A)" -> filteredTrips.sort(Comparator.comparing(Trip::getTripName, String.CASE_INSENSITIVE_ORDER).reversed());
            case "Date (Newest First)" -> filteredTrips.sort(Comparator.comparing(Trip::getStartDate).reversed());
            case "Date (Oldest First)" -> filteredTrips.sort(Comparator.comparing(Trip::getStartDate));
        }
        loadTripCards(filteredTrips);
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
