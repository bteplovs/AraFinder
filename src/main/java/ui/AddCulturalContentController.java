package ui;

import data.dao.SqlDao;
import data.dao.builder.CulturalContentBuilder;
import data.model.CulturalContent;
import data.model.MapPoint;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import ui.utils.FileHandler;

/** The controller for the add cultural content screen */
public class AddCulturalContentController {

    private static final Logger logger = LogManager.getLogger(AddCulturalContentController.class);

    private final BooleanProperty contentChanged = new SimpleBooleanProperty(false);
    private final BooleanProperty validKaupapaMaori = new SimpleBooleanProperty(false);

    MapPoint mapPoint;
    SqlDao<CulturalContent, @NotNull CulturalContentBuilder> dao;
    DetailedViewController detailedViewController;
    boolean editMode = false;
    CulturalContent editedCulturalContent;

    boolean validInfo = false;
    boolean validMaoriInfo = false;
    boolean validUrl = true;

    @FXML TextField urlTextField;
    @FXML TextArea infoTextBox;
    @FXML TextArea maoriInfoTextBox;
    @FXML Label infoErrorLabel;
    @FXML Label maoriInfoErrorLabel;
    @FXML Label urlErrorLabel;
    @FXML Label imageErrorLabel;
    @FXML Button addCulturalContentButton;
    @FXML Label charCounterLabel;
    @FXML Label maoriCharCounterLabel;
    @FXML Button resetButton;
    String filePath = getClass().getResource("/assets/Icon.png").toString();

    public AddCulturalContentController(
            MapPoint mapPoint, SqlDao<CulturalContent, @NotNull CulturalContentBuilder> dao) {
        this.dao = dao;
        this.mapPoint = mapPoint;
    }

    @FXML
    public void initialize() {
        urlErrorLabel.setVisible(false);
        imageErrorLabel.setVisible(false);
        addCulturalContentButton.setDisable(true);

        infoTextBox
                .textProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            validateInfo();
                            validateKaupapaMaori();
                        });

        urlTextField
                .textProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            validateURL(urlTextField.getText());
                            validateKaupapaMaori();
                        });

        maoriInfoTextBox
                .textProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            validateMaoriInfo();
                            validateKaupapaMaori();
                        });
        addCulturalContentButton.disableProperty().bind(validKaupapaMaori.not());
    }

    /**
     * Method called when the user wants to edit Kaupapa Maori. All fields are restored based on the Kaupapa Maori passed through.
     * Also Initializes listeners on all fields and binds a boolean variable to the disable property of the reset button which
     * enables the reset button, only when changes have been made.
     * @param culturalContent
     */
    public void configureEditMode(CulturalContent culturalContent) {
        infoTextBox.setText(culturalContent.getInfo());
        maoriInfoTextBox.setText(culturalContent.getMaoriInfo());
        urlTextField.setText(culturalContent.getUrl());
        filePath = culturalContent.getImage();
        addCulturalContentButton.setText("Save Kaupapa Maori");
        this.editMode = true;
        this.editedCulturalContent = culturalContent;
        resetButton.setDisable(false);

        resetButton.disableProperty().bind(contentChanged.not());

        addContentChangedListener();
    }

    /**
     * Adds listeners to the url and information text field which checks whether changes have been made
     */
    private void addContentChangedListener() {
        ChangeListener<Object> changeListener =
                (observable, oldValue, newValue) -> {
                    contentChanged.set(isContentChanged());
                };

        urlTextField.textProperty().addListener(changeListener);
        infoTextBox.textProperty().addListener(changeListener);
        maoriInfoTextBox.textProperty().addListener(changeListener);
    }

    /**
     * Determines whether the content of the Cultural Content has been changed or not
     * @return boolean value representing if changes have been made
     */
    private boolean isContentChanged() {
        boolean urlChanged = false;
        String url = urlTextField.getText();
        if (editedCulturalContent.getUrl() == null && url != null && !url.isEmpty()) {
            urlChanged = true;
        } else if (editedCulturalContent.getUrl() != null
                && url != null
                && !url.equals(editedCulturalContent.getUrl())) {
            urlChanged = true;
        }

        return !infoTextBox.getText().equals(editedCulturalContent.getInfo())
                || !maoriInfoTextBox.getText().equals(editedCulturalContent.getMaoriInfo())
                || urlChanged
                || !filePath.equals(editedCulturalContent.getImage());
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
        File initialDir = new File(System.getProperty("user.home"));
        if (initialDir.exists() && initialDir.isDirectory()) {
            fileChooser.setInitialDirectory(initialDir);
        }
        fileChooser
                .getExtensionFilters()
                .addAll(new FileChooser.ExtensionFilter("Image files", "*.jpg", "*.png", "*.jpeg"));

        // Return the file
        return fileChooser.showOpenDialog((Stage) infoErrorLabel.getScene().getWindow());
    }

    /**
     * Checks if a file is not too large (does not exceed 5MB).
     * Also handles the error messages related to file length.
     *
     * @param file - The File which length is checked
     * @return - boolean value of whether the file is of valid length (<5MB)
     */
    private boolean validFileLength(File file) {
        long maxBytes = 5 * 1024 * 1024;
        if (file.length() > maxBytes) {
            imageErrorLabel.setVisible(true);
            imageErrorLabel.setText("Image not selected due to being too large (exceeds 5MB)");
            return false;
        } else {
            imageErrorLabel.setVisible(false);
            return true;
        }
    }

    /**
     * Handles adding an image to Kaupapa Maori by saving it in a dedicated Repository
     * @throws URISyntaxException - Thrown when trying to get the directory path of the jar file
     *
     */
    @FXML
    void handleAddImage() throws URISyntaxException {

        imageErrorLabel.setVisible(false);
        File selectedFile = chooseFile();

        if (selectedFile == null || !validFileLength(selectedFile)) {
            return;
        }

        if (editMode) {
            contentChanged.set(true);
        }

        File imgfile = new File(selectedFile.getAbsolutePath());

        filePath = new FileHandler().storeFile(imgfile, "/KaupapaImages");
    }

    protected void setDetailedViewController(DetailedViewController detailedViewController) {
        this.detailedViewController = detailedViewController;
    }

    /**
     * clears all fields to empty text boxes or default images
     */
    @FXML
    private void handleClearButton() {
        infoTextBox.clear();
        maoriInfoTextBox.clear();
        urlTextField.clear();
        filePath = getClass().getResource("/assets/Icon.png").toString();
        contentChanged.set(true);
    }

    /**
     * Resets all the fields
     */
    @FXML
    private void handleResetButton() {
        infoTextBox.setText(editedCulturalContent.getInfo());
        maoriInfoTextBox.setText(editedCulturalContent.getMaoriInfo());
        urlTextField.setText(editedCulturalContent.getUrl());
        filePath = editedCulturalContent.getImage();
        contentChanged.set(false);
    }

    /**
     * Information (non-maori) is validated for non-emptiness and character size under 200
     */
    private void validateInfo() {

        int charCount = infoTextBox.getText().length();
        charCounterLabel.setText(charCount + "/200 Characters");

        if (infoTextBox.getText().trim().isEmpty()) {
            infoTextBox.setStyle("-fx-text-box-border: red");
            infoErrorLabel.setText("No information entered!");
            infoErrorLabel.setVisible(true);
            validInfo = false;
        } else if (charCount > 200) {
            infoTextBox.setStyle("-fx-text-box-border: red");
            charCounterLabel.setStyle("-fx-text-fill: red");
            infoErrorLabel.setVisible(true);
            infoErrorLabel.setText("Max Character limit of 200 exceeded!");
            validInfo = false;
        } else {
            infoTextBox.setStyle("-fx-text-box-border: green");
            charCounterLabel.setStyle("-fx-text-fill: black");
            infoErrorLabel.setVisible(false);
            validInfo = true;
        }
    }

    /**
     * Maori information text is validated for non-emptiness and character size under 200
     */
    private void validateMaoriInfo() {

        int maoriCharCount = maoriInfoTextBox.getText().length();
        maoriCharCounterLabel.setText(maoriCharCount + "/200 Characters");

        if (maoriInfoTextBox.getText().trim().isEmpty()) {
            maoriInfoTextBox.setStyle("-fx-text-box-border: red");
            maoriInfoErrorLabel.setText("No Maori translations entered!");
            maoriInfoErrorLabel.setVisible(true);
            validMaoriInfo = false;
        } else if (maoriCharCount > 200) {
            maoriInfoTextBox.setStyle("-fx-text-box-border: red");
            maoriCharCounterLabel.setStyle("-fx-text-fill: red");
            maoriInfoErrorLabel.setVisible(true);
            maoriInfoErrorLabel.setText("Max Character limit of 200 exceeded!");
            validMaoriInfo = false;
        } else {
            maoriInfoTextBox.setStyle("-fx-text-box-border: green");
            maoriCharCounterLabel.setStyle("-fx-text-fill: black");
            maoriInfoErrorLabel.setVisible(false);
            validMaoriInfo = true;
        }
    }

    /**
     * Checks if all the fields are valid
     * @return boolean variable identifying if all fields are valid
     */
    private boolean validateKaupapaMaori() {
        if (validInfo && validMaoriInfo && validUrl) {
            validKaupapaMaori.set(true);
            return true;
        } else {
            validKaupapaMaori.set(false);
            return false;
        }
    }

    /**
     * Ensures the URL entered is a valid url that exists and not random string of characters.
     * Handles all display of error message related to invalid URLs
     *
     * @param url is the url to check
     * @return a boolean value of true is the url is valid, false otherwise
     */
    private void validateURL(String url) {
        try {
            if (url != null && !url.trim().isEmpty()) {
                URL url1 = new URI(url).toURL();
            }
            urlTextField.setStyle("-fx-text-box-border: green");
            urlErrorLabel.setVisible(false);
            validUrl = true;
        } catch (java.net.MalformedURLException
                | java.net.URISyntaxException
                | java.lang.IllegalArgumentException e) {
            urlTextField.setStyle("-fx-text-box-border: red");
            urlErrorLabel.setVisible(true);
            validUrl = false;
        }
    }

    /**
     * Creates a new cultural content object and stores it in the dao before closing the current window if not in edit mode
     * If in edit mode, reset the attributes of the cultural content and then call a method to update its instance in the database
     *
     * @param url is url the user has entered into the text field
     * @param img is the image that the user has selected or the default AraFinder Icon
     * @param stage is the stage of the window that will be closed.
     */
    void createCulturalContent(String url, String img, Stage stage) {
        CulturalContentBuilder builder =
                editMode ? dao.update(editedCulturalContent) : dao.create();
        builder.image(img)
                .info(infoTextBox.getText())
                .maoriInfo(maoriInfoTextBox.getText())
                .url(url)
                .point(mapPoint)
                .build();
        detailedViewController.addCulturalContentCards();
        stage.close();
        successPopup();
    }

    /**
     *  Handles the event that add cultural content button is clicked. Checks that the URL field and info field contains
     *  valid input. If so, then calls createCulturalContent based on if URL is empty or not
     *
     * @param event allows the method to retrieve the stage of the current window which is used to pass to another method
     *
     */
    @FXML
    private void handleAddCulturalContent(ActionEvent event) {
        if (validKaupapaMaori.get()) {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            if (urlTextField.getText() == null || urlTextField.getText().isEmpty()) {
                createCulturalContent(null, filePath, stage);
            } else {
                createCulturalContent(urlTextField.getText(), filePath, stage);
            }
        }
    }

    /**
     * Creates popup informing user of save success
     *
     */
    private void successPopup() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Kaupapa Maori Saved!");
        alert.setHeaderText(null);
        alert.setContentText("Kaupapa Maori has been successfully saved!");
        alert.showAndWait();
    }
}
