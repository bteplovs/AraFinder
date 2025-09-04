package ui;

import data.Trip;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TripCardController {

    // TODO: CONSIDERATIONS: ONCE THE USER LEAVES TGE SCREEN.. SELECTED TRIP MUST BE SET TO NONE!

    private static final Logger logger = LogManager.getLogger(TripCardController.class);

    private Trip trip;
    private TripsController parentController;
    private String[] listStartDate;

    @FXML private GridPane tripCardGrid;
    @FXML private Label tripNameLabel;
    @FXML private Label dataPointLabel;
    @FXML private Label tripDateLabel;
    @FXML private Label tripDurationLabel;
    @FXML private Label tripStatusLabel;
    @FXML private ImageView dataPointImage;

    // TODO: add this to plan trip page as well!!!!!!!!!!!!

    @FXML
    public void initialize() {

    }

    @FXML
    private void handleCardClicked() {
        parentController.setSelectedTrip(trip);
        // TODO: change css?! to green shadow?
        tripCardGrid.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,100,0,0.75), 15, 0, 0, 5);");
    }

    @FXML
    private void handleOnMouseEnteredCard() {
        tripCardGrid.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 20, 0, 0, 5);");
    }

    @FXML
    private void handleOnMouseExitedCard() {
        // TODO: if user selects it then it must remain green!
        tripCardGrid.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
    }

    public String[] parseDate(LocalDate date) {
        return date.toString().split("-");
    }

    public String formatDate(String[] startDate, String[] endDate) {
        return startDate[2] + "/" + startDate[1] + "  -  " + endDate[2] + "/" + endDate[1];
    }

    public String formatDuration(LocalDate startDate, LocalDate endDate) {
        // TODO: THIS REQUIRES A LOT OF EXTRA VALIDATION (what if 1 month trip...)... MUST DO AT SOME POINT... zzZZZzz
        String daysBetween = Long.toString(ChronoUnit.DAYS.between(startDate, endDate));
        return daysBetween + " days";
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