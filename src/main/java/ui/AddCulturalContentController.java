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
import javafx.scene.control.Button;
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
    @FXML Label infoErrorLabel;
    @FXML Label urlErrorLabel;
    @FXML Label imageErrorLabel;
    @FXML Button addKaupapaButton;
    @FXML String filePath = null;
    @FXML Label wordCounterLabel;

    public AddCulturalContentController(MapPoint mapPoint, Dao dao) {
        this.dao = dao;
        this.mapPoint = mapPoint;
    }

    @FXML
    public void initialize() {
        urlErrorLabel.setVisible(false);
        imageErrorLabel.setVisible(false);
        addKaupapaButton.setDisable(true);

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
                        new FileChooser.ExtensionFilter("JPG Image", "*.jpg"),
                        new FileChooser.ExtensionFilter("PNG Image", "*.png"),
                        new FileChooser.ExtensionFilter("JPEG Image", "*.jpeg"));

        // Return the file
        return fileChooser.showOpenDialog((Stage) infoErrorLabel.getScene().getWindow());
    }

    /**
     * Gets the directory of the images which will be relative to the jar file (In the same parent directory).
     * @param dirName - The names of the folder to store all images in
     * @return - The directory that images are stored in
     * @throws URISyntaxException thrown when converting a file path location to URL fails
     */
    private File getTargetDir(String dirName) throws URISyntaxException {
        File jarFileDir =
                new File(
                                getClass()
                                        .getProtectionDomain()
                                        .getCodeSource()
                                        .getLocation()
                                        .toURI()
                                        .getPath())
                        .getParentFile();
        File directory = new File(jarFileDir.getAbsolutePath() + dirName);

        // Check if directory exists, if not then create it
        if (!directory.exists() || !directory.isDirectory()) {
            Path newDirPath = Paths.get(jarFileDir.getAbsolutePath() + dirName);
            try {
                Files.createDirectories(newDirPath);
            } catch (IOException e) {
                logger.error(e);
            }
        }
        return directory;
    }

    /**
     * Handles adding an image to cultural content by saving it in a dedicated Repository relative to the jar file
     * @throws URISyntaxException - Thrown when trying to get the directory path of the jar file
     */
    @FXML
    void handleAddImage() throws URISyntaxException {

        File selectedFile = chooseFile();

        File imgFile = null;
        if (selectedFile != null) {
            imgFile = new File(selectedFile.getAbsolutePath());
        } else {
            return;
        }

        // Get Jarfile directory
        File directory = getTargetDir("/KaupapaImages");

        // Copy the file to the new directory
        File targetFile = new File(directory, imgFile.getName());
        try {
            Files.copy(
                    imgFile.toPath(),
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

    protected void setDetailedViewController(DetailedViewController detailedViewController) {
        this.detailedViewController = detailedViewController;
    }

    /**
     * Information is validated to for emptiness
     * @param textArea - The box where information is entered
     * @return - a boolean verifying if information is entered or not
     */
    private boolean validateInfo(TextArea textArea) {
        boolean validInfo = true;

        int wordCount = infoTextBox.getText().split("\\s+").length;
        wordCounterLabel.setText(wordCount + "/200 words");

        if (textArea.getText().trim().isEmpty()) {
            textArea.setStyle("-fx-text-box-border: red");
            infoErrorLabel.setText("ERROR! Text Information is empty!");
            infoErrorLabel.setVisible(true);
            addKaupapaButton.setDisable(true);
            validInfo = false;
        } else if (wordCount > 200) {
            textArea.setStyle("-fx-text-box-border: red");
            wordCounterLabel.setStyle("-fx-text-fill: red");
            infoErrorLabel.setVisible(true);
            infoErrorLabel.setText("Max word limit of 200 exceeded!");
            addKaupapaButton.setDisable(true);
            validInfo = false;
        } else {
            textArea.setStyle("-fx-text-box-border: green");
            wordCounterLabel.setStyle("-fx-text-fill: black");
            addKaupapaButton.setDisable(false);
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
            addKaupapaButton.setDisable(false);
            return true;
        } catch (java.net.MalformedURLException
                | java.net.URISyntaxException
                | java.lang.IllegalArgumentException e) {
            urlTextField.setStyle("-fx-text-box-border: red");
            urlErrorLabel.setVisible(true);
            addKaupapaButton.setDisable(true);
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
     * A method that handles the creation of cultural content with the optional fields of Image and URL
     * @param url - url for extra information
     * @param img - Image the user has chosen
     * @param stage - stage of the window
     */
    private void handleOptionalFields(String url, String img, Stage stage) {
        createCulturalContent(infoTextBox.getText(), url, img, stage);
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
            infoErrorLabel.setVisible(true);
        } else if (validateURL(urlTextField.getText())) {
            urlErrorLabel.setVisible(false);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            if (urlTextField.getText().isEmpty() & filePath == null) {
                handleOptionalFields(
                        null, getClass().getResource("/assets/Icon.png").toString(), stage);
            } else if (urlTextField.getText().isEmpty() & filePath != null) {
                handleOptionalFields(null, filePath, stage);
            } else if (!urlTextField.getText().isEmpty() & filePath == null) {
                handleOptionalFields(
                        urlTextField.getText(),
                        getClass().getResource("/assets/Icon.png").toString(),
                        stage);
            } else {
                handleOptionalFields(urlTextField.getText(), filePath, stage);
            }
        } else {
            urlErrorLabel.setVisible(true);
            urlErrorLabel.setText("ERROR! Invalid URL");
        }
    }
}
