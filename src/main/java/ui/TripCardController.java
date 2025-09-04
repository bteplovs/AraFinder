package ui;

import data.Trip;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;

public class TripCardController {

    private static final Logger logger = LogManager.getLogger(TripCardController.class);

    private Trip trip;
    private TripsController parentController;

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

    public String formatDate() {
        return "";
        // TODO: get the trip start/end date from Dao and format it for printing on screen
    }

    public String formatDuration() {
        return "";
    }

    public String formatStatus() {
        return "";
    }

    @FXML
    private void dataPointLabelClicked() {
        // TODO: send user to more info page of datapoint!
        System.out.println("Data point clicked");
    }

    // TODO: eventually replace this with css styling e.g .dataPointLabel:hover
    @FXML
    private void dataPointLabelMouseEntered() {
        dataPointLabel.setStyle("-fx-underline: true; -fx-text-fill: blue;");
    }

    @FXML
    private void dataPointLabelMouseExited() {
        dataPointLabel.setStyle("-fx-underline: false; -fx-text-fill: black;");
    }

    public void setData(Trip trip, TripsController parentController) {
        this.trip = trip;
        this.parentController = parentController;

        tripNameLabel.setText(trip.getTripName());
        tripDateLabel.setText(formatDate());
        tripDurationLabel.setText(formatDuration());
        tripStatusLabel.setText(formatStatus());
        // dataPointImage.setImage(trip.getDestination().getURL()); IF DATAPOINT HAS IMAGE!
    }

    @FXML
    private void handleCardClicked() {
        parentController.setSelectedTrip(trip);
        System.out.println("Card clicked");
    }

}