package ui;

import data.*;
import data.model.MapPoint;
import java.net.URI;
import java.net.URL;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** The controller for the add cultural content screen */
public class AddCulturalContentController {

    private static final Logger logger = LogManager.getLogger(AddCulturalContentController.class);

    MapPoint mapPoint;
    Dao dao;
    DetailedViewController detailedViewController;

    @FXML TextField urlTextField;
    @FXML TextArea infoTextBox;
    @FXML Label infoErrorLabel;
    @FXML Label urlErrorLabel;
    @FXML Label imageErrorLabel;

    public AddCulturalContentController(MapPoint mapPoint, Dao dao) {
        this.dao = dao;
        this.mapPoint = mapPoint;
    }

    @FXML
    public void initialize() {
        urlErrorLabel.setVisible(false);
        imageErrorLabel.setVisible(false);

        infoTextBox
                .textProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            validateInfo(infoTextBox);
                        });

        urlTextField
                .textProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            validateURL(urlTextField.getText());
                        });
    }

    @FXML
    private void handleAddImage() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Add Image feature Error");
        alert.setHeaderText(null);
        alert.setContentText(
                "Add Image feature not implemented yet. To be implemented in deliverable 3!");
        alert.showAndWait();
    }

    protected void setDetailedViewController(DetailedViewController detailedViewController) {
        this.detailedViewController = detailedViewController;
    }

    /**
     * Information is validated to for emptiness
     * @param textArea
     * @return
     */
    private boolean validateInfo(TextArea textArea) {
        boolean validInfo = true;
        if (textArea.getText().trim().isEmpty()) {
            textArea.setStyle("-fx-text-box-border: red");
            infoErrorLabel.setVisible(true);
            validInfo = false;
        } else {
            textArea.setStyle("-fx-text-box-border: green");
            infoErrorLabel.setVisible(false);
        }
        return validInfo;
    }

    /**
     * Ensures the URL entered is a valid url that exists and not random string of characters
     *
     * @param url is the url to check
     * @return a boolean value of true is the url is valid, false otherwise
     */
    private Boolean validateURL(String url) {
        try {
            if (!url.trim().isEmpty()) {
                URI uri = new URI(url);
                URL contenturl = uri.toURL();
            }
            urlTextField.setStyle("-fx-text-box-border: green");
            urlErrorLabel.setVisible(false);
            return true;
        } catch (java.net.MalformedURLException
                | java.net.URISyntaxException
                | java.lang.IllegalArgumentException e) {
            urlTextField.setStyle("-fx-text-box-border: red");
            urlErrorLabel.setVisible(true);
            return false;
        }
    }

    /**
     * Creates a new cultural content object and stores it in the dao before closing the current window
     *
     * @param textInfo is the string of information that the user has entered
     * @param url is url the user has entered into the text field
     * @param img is the image that the user has selected or the default AraFinder Icon
     * @param stage is the stage of the window that will be closed.
     */
    private void createCulturalContent(String textInfo, String url, String img, Stage stage) {
        dao.saveNewCulturalContent(this.mapPoint, img, textInfo, url);
        detailedViewController.addCulturalContentCards();
        stage.close();
    }

    /**
     *  Handles the event that add cultural content button is clicked. If the info box or url textfield is empty or the
     *  url is invalid or the number of words is greater than 200, an error label is displayed with specific messages
     *  for each error. Otherwise, new cultural content is created.
     *
     * @param event allows the method to retrieve the stage of the current window which is used to pass to another method
     *
     */
    @FXML
    private void handleAddCulturalContent(ActionEvent event) {
        if (!validateInfo(infoTextBox)) {
            infoErrorLabel.setText("ERROR! Text Information is empty!");
        } else if (infoTextBox.getText().split("\\s+").length > 200) {
            infoErrorLabel.setVisible(true);
            infoErrorLabel.setText("Max word limit of 200 exceeded!");
        } else if (validateURL(urlTextField.getText()) || urlTextField.getText().isEmpty()) {
            urlErrorLabel.setVisible(false);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            if (urlTextField.getText().isEmpty()) {
                createCulturalContent(
                        infoTextBox.getText(),
                        null,
                        getClass().getResource("/assets/Icon.png").toString(),
                        stage);
            } else {
                createCulturalContent(
                        infoTextBox.getText(),
                        urlTextField.getText(),
                        getClass().getResource("/assets/Icon.png").toString(),
                        stage);
            }
        } else {
            urlErrorLabel.setVisible(true);
            urlErrorLabel.setText("ERROR! Invalid URL");
        }
    }
}
