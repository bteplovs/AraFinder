package ui.components;

import data.dao.SqlDao;
import data.dao.builder.TripBuilder;
import data.model.Trip;
import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.PopOver;
import org.jetbrains.annotations.NotNull;
import service.TripPdfExporter;
import ui.DetailedViewController;
import ui.NavigationManager;
import ui.TripPlannerController;
import ui.utils.ExternalURIHandler;
import ui.utils.PopOverBuilder;

/** The controller for each trip card that shows on the trips screen */
public class TripCardController {

    private static final Logger logger = LogManager.getLogger(TripCardController.class);

    private Trip trip;

    private PopOver cardPopOver;

    private SqlDao<Trip, @NotNull TripBuilder> dao;
    private NavigationManager navigationManager;

    @FXML private GridPane tripCardGrid;
    @FXML private Label tripNameLabel;
    @FXML private Label dataPointLabel;
    @FXML private Label tripDateLabel;
    @FXML private Label tripDurationLabel;
    @FXML private Label tripStatusLabel;
    @FXML private ImageView dataPointImage;
    @FXML private Button cardActionButton;
    @FXML private StackPane imageParent;

    private VBox parentContainer;
    private VBox rootCard;

    public void setDao(SqlDao<Trip, @NotNull TripBuilder> dao) {
        this.dao = dao;
    }

    @FXML
    private void initialize() {

        // ROUNDED CORNERS ON PICTURES!
        dataPointImage.setPreserveRatio(false);

        Rectangle clip = new Rectangle();
        clip.arcWidthProperty().set(10);
        clip.arcHeightProperty().set(10);

        clip.widthProperty().bind(imageParent.widthProperty());
        clip.heightProperty().bind(imageParent.heightProperty());
        imageParent.setClip(clip);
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

    @FXML
    private void handleCardActions() {
        setupCardPopOver();
        cardPopOver.show(cardActionButton);
    }

    private void setupCardPopOver() {
        if (cardPopOver != null) return; // already initialized

        Button editButton = new Button("Edit Trip");
        Button deleteButton = new Button("Delete Trip");
        Button exportButton = new Button("Export PDF");
        Button viewButton = new Button("View Location");

        editButton.getStyleClass().add("secondary");
        deleteButton.getStyleClass().add("secondary");
        exportButton.getStyleClass().add("secondary");
        viewButton.getStyleClass().add("secondary");

        editButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.setMaxWidth(Double.MAX_VALUE);
        exportButton.setMaxWidth(Double.MAX_VALUE);
        viewButton.setMaxWidth(Double.MAX_VALUE);

        editButton.setOnAction(e -> handleEditTrip());
        deleteButton.setOnAction(e -> handleDeleteTrip());
        exportButton.setOnAction(e -> handleExportPDF());
        viewButton.setOnAction(e -> handleLocationClicked());

        VBox popContent = new VBox(4, editButton, viewButton, exportButton, deleteButton);

        cardPopOver =
                new PopOverBuilder()
                        .withTitle("Trip Actions")
                        .withContent(popContent)
                        .withArrowSize(5)
                        .withWidth(175)
                        .withDetachable(false)
                        .withArrowLocation(PopOver.ArrowLocation.TOP_RIGHT)
                        .build();
    }

    /**
     * Formats the trips length in days label
     *
     * @param startDate The trips start date
     * @param endDate The trips end date
     * @return The length of the trip in days
     */
    public String formatDuration(LocalDate startDate, LocalDate endDate) {
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate.plusDays(1));
        return (daysBetween) + " days";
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

        String mediumStart =
                trip.getStartDate().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM));
        String mediumEnd =
                trip.getEndDate().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM));

        tripNameLabel.setText(trip.getTripName());
        tripDateLabel.setText(mediumStart + " - " + mediumEnd);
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
