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
    @FXML Label errorLabel;

    public AddCulturalContentController(MapPoint mapPoint, Dao dao) {
        this.dao = dao;
        this.mapPoint = mapPoint;
    }

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
    }

    @FXML
    void handleAddImage() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Add Image feature Error");
        alert.setHeaderText(null);
        alert.setContentText(
                "Add Image feature not implemented yet. To be implemented in deliverable 3!");
        alert.showAndWait();
    }

    void setDetailedViewController(DetailedViewController detailedViewController) {
        this.detailedViewController = detailedViewController;
    }

    /**
     * Ensures the URL entered is a valid url that exists and not random string of characters
     *
     * @param url is the url to check
     * @return a boolean value of true is the url is valid, false otherwise
     */
    Boolean validateURL(String url) {
        try {
            URI uri = new URI(url);
            URL contenturl = uri.toURL();
            return true;
        } catch (java.net.MalformedURLException
                | java.net.URISyntaxException
                | java.lang.IllegalArgumentException e) {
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
    void createCulturalContent(String textInfo, String url, String img, Stage stage) {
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
    void handleAddCulturalContent(ActionEvent event) {
        if (infoTextBox.getText().isBlank()) {
            errorLabel.setVisible(true);
            errorLabel.setText("ERROR! Text Information is empty!");
        } else if (infoTextBox.getText().split("\\s+").length > 200) {
            errorLabel.setVisible(true);
            errorLabel.setText("Max word limit of 200 exceeded!");
        } else if (urlTextField.getText().isBlank()) {
            errorLabel.setVisible(true);
            errorLabel.setText("ERROR! URL is empty!");
        } else {
            if (validateURL(urlTextField.getText())) {
                errorLabel.setVisible(false);
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                createCulturalContent(
                        infoTextBox.getText(),
                        urlTextField.getText(),
                        getClass().getResource("/assets/Icon512x512.png").toString(),
                        stage);
            } else {
                errorLabel.setVisible(true);
                errorLabel.setText("ERROR! Invalid URL");
            }
        }
    }
}
