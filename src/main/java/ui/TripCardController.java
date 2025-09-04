package ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;

public class TripCardController {

    private static final Logger logger = LogManager.getLogger(TripCardController.class);

    @FXML
    private Label tripNameLabel;
    @FXML
    private Label dataPointLabel;
    @FXML
    private Label tripDateLabel;
    @FXML
    private Label tripDurationLabel;
    @FXML
    private Label tripStatusLabel;
    @FXML
    private ImageView dataPointImage;


    // TODO: add this to plan trip page as well!!!!!!!!!!!!

    @FXML
    public void initialize() {
        logger.debug("TripCardController initialized.");
        // TODO: Use set data to set the fields of the trip from dao!
    }

    public void setData(String tripName, String dataPoint, String date, String duration, String status) {
        tripNameLabel.setText(tripName);
        dataPointLabel.setText(dataPoint);
        tripDateLabel.setText(date);
        tripDurationLabel.setText(duration);
        tripStatusLabel.setText(status);
        if (dataPointImage.getImage() == null) {
            dataPointImage.setImage(new Image("/assets/icon.png"));
        } else {
            // TODO: add image from dao! OR let user choose their own image for trips!?
            dataPointImage.setImage(new Image("/assets/icon.png"));
        }
    }


    public String formatDate() {
        return "";
        // TODO: get the trip start/end date from Dao and format it for printing on screen
    }

    // Event handlers if any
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

    public void setData(String tripName, LocalDate endDate, LocalDate startDate) {
        tripNameLabel.setText(tripName);
        dataPointLabel.setText(endDate.toString());
        tripDateLabel.setText(startDate.toString());
    }
}