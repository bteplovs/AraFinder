package ui;

import data.Trip;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class TripCardController extends ScreenController {

    // TODO: CONSIDERATIONS: ONCE THE USER LEAVES TGE SCREEN.. SELECTED TRIP MUST BE SET TO NONE!

    private static final Logger logger = LogManager.getLogger(TripCardController.class);

    private Trip trip;

    private boolean isTripCompleted = false;

    @FXML private GridPane tripCardGrid;
    @FXML private Label tripNameLabel;
    @FXML private Label dataPointLabel;
    @FXML private Label tripDateLabel;
    @FXML private Label tripDurationLabel;
    @FXML private Label tripStatusLabel;
    @FXML private ImageView dataPointImage;
    @FXML private VBox rootVBox;

    //Buttons
    @FXML private Button editTripButton;
    @FXML private Button deleteTripButton;
    @FXML private Button viewMoreTripDetailsButton;
    @FXML private CheckBox tripCompletedCheckBox;

    //Injected vbox from parent scene
    private VBox parentContainer;
    private VBox rootCard;

    // TODO: add this to plan trip page as well!!!!!!!!!!!!

    @FXML
    public void initialize() {}

    @FXML
    private void handleEditTrip() {
        // TODO: Navigate to edit page with selected trip, make sure to add in trip planner constructor a trip so it can be injected into the page
        getNavigationManager().setScreen(new TripPlannerController(trip));
    }

    @FXML
    private void handleDeleteTrip() {
        // TODO: make this code cleaner and... change the button names or something!

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Trip");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete this trip? This action cannot be undone.");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.get() == ButtonType.OK) {
            getDao().deleteTrip(trip);
            parentContainer.getChildren().remove(rootCard);
        }
    }

    @FXML
    private void handleMoreDetails() {
        // TODO: Potentially another page to show more advanced details about a trip e.g cost, distance, suggestions, accomodation, cultural content
    }

    @FXML
    private void handleTripCompleted() {
        isTripCompleted = tripCompletedCheckBox.isSelected();

        if (isTripCompleted) {
            tripCardGrid.setStyle("-fx-background-color: #e0ffe0; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
            editTripButton.setDisable(true);
        } else {
            tripCardGrid.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
            editTripButton.setDisable(false);
        }
    }

    @FXML
    private void handleOnMouseEnteredCard() {
        if (!isTripCompleted) {
            tripCardGrid.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 20, 0, 0, 5);");
        }
    }

    @FXML
    private void handleOnMouseExitedCard() {
        if (!isTripCompleted) {
            tripCardGrid.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        }
    }

    public String[] parseDate(LocalDate date) {
        return date.toString().split("-");
    }

    public String formatDate(String[] startDate, String[] endDate) {
        return startDate[2] + "/" + startDate[1] + "  -  " + endDate[2] + "/" + endDate[1];
    }

    public String formatDuration(LocalDate startDate, LocalDate endDate) {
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

    public void setCard(Trip trip, VBox parentContainer, VBox rootCard) {
        this.trip = trip;
        this.parentContainer = parentContainer;
        this.rootCard = rootCard;

        String[] listStartDate = parseDate(trip.getStartDate());
        String[] listEndDate = parseDate(trip.getEndDate());

        tripNameLabel.setText(trip.getTripName());
        tripDateLabel.setText(formatDate(listStartDate, listEndDate));
        tripDurationLabel.setText(formatDuration(trip.getStartDate(), trip.getEndDate()));
        tripStatusLabel.setText(formatStatus(trip.getStartDate(), trip.getEndDate()));
        // dataPointImage.setImage(trip.getDestination().getURL()); IF DATAPOINT HAS IMAGE!
        // dataPointLabel.setText(trip.getDestination().getName()); Data point name
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/tripCard.fxml";
    }

    @Override
    public String getTitle() {
        return "Trip card";
    }

    @Override
    public Screen getScreenId() {
        return Screen.TRIP_CARD;
    }
}