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

import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class TripCardController extends ScreenController {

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

    //Buttons
    @FXML private Button editTripButton;

    // Injected vbox from parent scene
    private VBox parentContainer;
    private VBox rootCard;

    @FXML
    private void handleEditTrip() {
        getNavigationManager().setScreen(new TripPlannerController(trip));
    }

    @FXML
    private void handleDeleteTrip() {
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

    @FXML
    private void handleLocationClicked() {
        // getNavigationManager().setScreen(new TripPlannerController(trip));
        System.out.println("Clicked on location");
    }

    @FXML
    private void handleLocationEntered() {
        dataPointLabel.setStyle("-fx-text-fill: blue; -fx-underline: true;");
    }

    @FXML
    private void handleLocationExited() {
        dataPointLabel.setStyle("-fx-text-fill: black; -fx-underline: false;");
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

        // If URL exists set, else set it to araFinder logo as default
        if (trip.getDestination() != null && trip.getDestination().getThumbnail() != null) {
            URL thumbnailUrl = trip.getDestination().getThumbnail();
            Image image = new Image(thumbnailUrl.toExternalForm(), true);
            dataPointImage.setImage(image);
        } else {
            Image defaultImage = new Image(getClass().getResource("/assets/Icon.png").toExternalForm());
            dataPointImage.setImage(defaultImage);
        }
        dataPointLabel.setText(trip.getDestination().getName());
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