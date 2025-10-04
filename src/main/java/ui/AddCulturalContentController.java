package ui;

import data.*;
import data.model.MapPoint;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** The controller for the add cultural content screen */
public class AddCulturalContentController {

    private static final Logger logger = LogManager.getLogger(AddCulturalContentController.class);

    MapPoint mapPoint;
    Dao dao;
    DetailedViewController detailedViewController;
    Stage stage;

    @FXML TextField urlTextField;
    @FXML TextArea infoTextBox;
    @FXML Label errorLabel;
    String filePath = null;

    public AddCulturalContentController(MapPoint mapPoint, Dao dao) {
        this.dao = dao;
        this.mapPoint = mapPoint;
    }

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
    }

    /**
     * Method which is called to set up the file chooser when adding Kaupapa Maori,
     * allowing users to select image files
     * @return a File object of an image that the user has selected
     */
    public File chooseFile() {
        // Set up the file chooser
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Resource File");
        // fileChooser.setInitialDirectory(new File("C:\\"));
        File initialDir = new File(System.getProperty("user.home"));
        if (initialDir.exists() && initialDir.isDirectory()) {
            fileChooser.setInitialDirectory(initialDir);
        }
        fileChooser
                .getExtensionFilters()
                .addAll(
                        new FileChooser.ExtensionFilter("Image files", "*.jpg", "*.png", "*.jpeg"));

        // Return the file
        return fileChooser.showOpenDialog((Stage) errorLabel.getScene().getWindow());
    }

    /**
     * Handles adding an image to cultural content by saving it in a dedicated Repository relative to the jar file
     * @throws URISyntaxException - Thrown when trying to get the directory path of the jar file
     *
     * Some code used from stack overflow - <a href="https://stackoverflow.com/questions/320542/how-to-get-the-path-of-a-running-jar-file#comment12681848_6849255">...</a>
     */
    @FXML
    void handleAddImage() throws URISyntaxException {

        File selectedFile = chooseFile();
        File imgfile = new File(selectedFile.getAbsolutePath());
        // Get Jar file
        File jarFileDir =
                new File(
                                getClass()
                                        .getProtectionDomain()
                                        .getCodeSource()
                                        .getLocation()
                                        .toURI()
                                        .getPath())
                        .getParentFile();
        File directory = new File(jarFileDir.getAbsolutePath() + "/KaupapaImages");

        // Check if directory exists, if not then create it
        if (!directory.exists() || !directory.isDirectory()) {
            Path newDirPath = Paths.get(jarFileDir.getAbsolutePath() + "/KaupapaImages");
            try {
                Files.createDirectories(newDirPath);
            } catch (IOException e) {
                logger.error(e);
            }
        }

        // Copy the file to the new directory
        File targetFile = new File(directory, imgfile.getName());
        try {
            Files.copy(
                    imgfile.toPath(),
                    targetFile.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (java.io.IOException e) {
            logger.error(e);
        }

        // Store the new filepath
        try {
            filePath = targetFile.toURI().toURL().toExternalForm();
        } catch (java.net.MalformedURLException e) {
            logger.error(e);
        }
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
                if (filePath != null) {
                    createCulturalContent(
                            infoTextBox.getText(), urlTextField.getText(), filePath, stage);
                } else {
                    createCulturalContent(
                            infoTextBox.getText(),
                            urlTextField.getText(),
                            getClass().getResource("/assets/Icon.png").toString(),
                            stage);
                }
            } else {
                errorLabel.setVisible(true);
                errorLabel.setText("ERROR! Invalid URL");
            }
        }
    }
}
