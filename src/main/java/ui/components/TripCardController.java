package ui.components;

import data.dao.SqlDao;
import data.dao.builder.TripBuilder;
import data.model.Trip;
import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import service.TripPdfExporter;
import ui.DetailedViewController;
import ui.NavigationManager;
import ui.TripPlannerController;
import ui.utils.ExternalURIHandler;

/** The controller for each trip card that shows on the trips screen */
public class TripCardController {

    private static final Logger logger = LogManager.getLogger(TripCardController.class);

    private Trip trip;

    private SqlDao<Trip, @NotNull TripBuilder> dao;
    private NavigationManager navigationManager;

    @FXML private GridPane tripCardGrid;
    @FXML private Label tripNameLabel;
    @FXML private Label dataPointLabel;
    @FXML private Label tripDateLabel;
    @FXML private Label tripDurationLabel;
    @FXML private Label tripStatusLabel;
    @FXML private ImageView dataPointImage;

    private VBox parentContainer;
    private VBox rootCard;

    public void setDao(SqlDao<Trip, @NotNull TripBuilder> dao) {
        this.dao = dao;
    }

    public void setNavigationManager(NavigationManager navigationManager) {
        this.navigationManager = navigationManager;
    }

    @FXML
    private void handleEditTrip() {
        navigationManager.setScreen(new TripPlannerController(trip));
    }

    @FXML
    private void handleDeleteTrip() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Trip");
        alert.setHeaderText(null);
        alert.setContentText(
                "Are you sure you want to delete this trip? This action cannot be undone.");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.orElse(null) == ButtonType.OK) {
            dao.delete(trip);
            parentContainer.getChildren().remove(rootCard);
        }
    }

    @FXML
    private void handleOnMouseEnteredCard() {
        tripCardGrid.setStyle(
                "-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.25), 10, 0, 0, 5);");
    }

    @FXML
    private void handleOnMouseExitedCard() {
        tripCardGrid.setStyle(
                "-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
    }

    @FXML
    private void handleLocationClicked() {
        navigationManager.setScreen(new DetailedViewController(trip.getDestination()));
    }

    @FXML
    private void handleLocationEntered() {
        dataPointLabel.setStyle("-fx-text-fill: blue; -fx-underline: true;");
        dataPointLabel.setCursor(Cursor.HAND);
    }

    @FXML
    private void handleLocationExited() {
        dataPointLabel.setStyle("-fx-text-fill: black; -fx-underline: false;");
        dataPointLabel.setCursor(Cursor.DEFAULT);
    }

    @FXML
    private void handleExportPDF() {
        Window window = parentContainer.getScene().getWindow();
        TripPdfExporter builder = new TripPdfExporter(trip);
        String outputPath = chooseOutputPath(window);
        if (outputPath == null) return; // user cancelled save

        if (builder.savePDF(outputPath)) ExternalURIHandler.openFile(outputPath);
    }

    /**
     * Support function parses the start/end dates by separating the year-month-day
     *
     * @param date A LocalDate date
     * @return An array of strings holding [year, month, day]
     */
    public String[] parseDate(LocalDate date) {
        return date.toString().split("-");
    }

    /**
     * Formats the start/end date
     *
     * @param startDate The trips start date
     * @param endDate The trips end date
     * @return The start/end dates as a string of the trip in the format "day/month - day/month"
     */
    public String formatDate(String[] startDate, String[] endDate) {
        return startDate[2] + "/" + startDate[1] + "  -  " + endDate[2] + "/" + endDate[1];
    }

    /**
     * Formats the trips length in days label
     *
     * @param startDate The trips start date
     * @param endDate The trips end date
     * @return The length of the trip in days
     */
    public String formatDuration(LocalDate startDate, LocalDate endDate) {
        String daysBetween = Long.toString(ChronoUnit.DAYS.between(startDate, endDate));
        return daysBetween + " days";
    }

    /**
     * Formats the trips status label
     *
     * @param startDate The trips start date
     * @param endDate The trips end date
     * @return The status of their trip (past, in progress, or upcoming)
     */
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

    /**
     * Support function which opens a file browser in the parent scene on the users device
     * and returns the path of the saved trip PDF the user selected
     *
     * @param ownerWindow The parent controller of the trip card which the file explorer attaches to
     * @return A String of the absolute path of the saved pdf on the users device
     */
    private String chooseOutputPath(Window ownerWindow) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Trip PDF");

        fileChooser.setInitialFileName(trip.getTripName() + ".pdf");

        File file = fileChooser.showSaveDialog(ownerWindow);
        if (file != null) {
            String path = file.getAbsolutePath();

            if (!path.toLowerCase().endsWith(".pdf")) {
                path += ".pdf";
            }
            return path;
        }
        return null;
    }

    /**
     * Sets the labels and image of each card, passes the
     * trip whose attributes will be set in the respective
     * labels as well as the cards parent container and root
     * element, this supports deletion of cards.
     *
     * @param trip The trip whose attributes are set to labels
     * @param parentContainer The parent container of the cards from TripsController
     * @param rootCard The root element of the Card
     */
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
        dataPointLabel.setText(trip.getDestination().getName());

        // If URL exists set, else set it to AraFinder logo as default
        if (trip.getDestination().getThumbnail() != null) {
            URL thumbnailUrl = trip.getDestination().getThumbnail();
            Image image = new Image(thumbnailUrl.toExternalForm(), true);
            dataPointImage.setImage(image);
        } else {
            Image defaultImage =
                    new Image(getClass().getResource("/assets/Icon512x512.png").toExternalForm());
            dataPointImage.setImage(defaultImage);
        }
    }
}
