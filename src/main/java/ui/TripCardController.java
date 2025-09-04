package ui;

import data.Trip;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TripCardController {

    private static final Logger logger = LogManager.getLogger(TripCardController.class);

    private Trip trip;
    private TripsController parentController;
    private String[] listStartDate;

    @FXML private Label tripNameLabel;
    @FXML private Label dataPointLabel;
    @FXML private Label tripDateLabel;
    @FXML private Label tripDurationLabel;
    @FXML private Label tripStatusLabel;
    @FXML private ImageView dataPointImage;


    // TODO: add this to plan trip page as well!!!!!!!!!!!!

    @FXML
    public void initialize() {
        logger.debug("TripCardController initialized.");
        // TODO: Use set data to set the fields of the trip from dao!
    }

    @FXML
    private void handleCardClicked() {
        parentController.setSelectedTrip(trip);
        // TODO: change css?! to green shadow?
    }

    public String[] parseDate(LocalDate date) {
        return date.toString().split("-");
    }

    public String formatDate(String[] startDate, String[] endDate) {
        return startDate[2] + "/" + startDate[1] + " - " + endDate[2] + "/" + endDate[1];
    }

    public String formatDuration(LocalDate startDate, LocalDate endDate) {
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
        return Long.toString(daysBetween);
    }

    public String formatStatus(LocalDate startDate, LocalDate endDate) {
        LocalDate today = LocalDate.now();
        if (today.isBefore(startDate)) {
            return "Upcoming";
        } else if (today.isAfter(endDate)) {
            return "Past";
        } else {
            return "In Progress";
        }
    }

    public void setData(Trip trip, TripsController parentController) {
        this.trip = trip;
        this.parentController = parentController;

        String[] listStartDate = parseDate(trip.getStartDate());
        String[] listEndDate = parseDate(trip.getEndDate());

        tripNameLabel.setText(trip.getTripName());
        tripDateLabel.setText(formatDate(listStartDate, listEndDate));
        tripDurationLabel.setText(formatDuration(trip.getStartDate(), trip.getEndDate()));
        tripStatusLabel.setText(formatStatus(trip.getStartDate(), trip.getEndDate()));
        // dataPointImage.setImage(trip.getDestination().getURL()); IF DATAPOINT HAS IMAGE!
        // dataPointLabel.setText(trip.getDestination().getName()); Data point name
    }
}