package ui;

import data.CulturalContent;
import data.Dao;
import data.WalkingRoute;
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

import java.io.File;
import java.net.URI;
import java.net.URL;

public class AddCulturalContentController extends ScreenController{

    private static final Logger logger = LogManager.getLogger(AddCulturalContentController.class);

    @FXML TextField urlTextField;
    @FXML TextArea infoTextBox;
    @FXML Label errorLabel;

    WalkingRoute route;
    Dao dao;

    public AddCulturalContentController(WalkingRoute route, Dao dao) {
        this.dao = dao;
        this.route = route;
    }


    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
    }


    @FXML
    void handleAddImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Resource File");
        fileChooser.setInitialDirectory(new File("C:\\"));
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("JPG Image", "*.jpg"),
                new FileChooser.ExtensionFilter("PNG Image", "*.png"),
                new FileChooser.ExtensionFilter("JPEG Image", "*jpeg"));
        File file = fileChooser.showOpenDialog(null);

    }

    Boolean validateURL(String url) {
        try {
            URI uri = new URI(url);
            URL contenturl = uri.toURL();
            return true;
        } catch (java.net.MalformedURLException | java.net.URISyntaxException | java.lang.IllegalArgumentException e) {
            return false;
        }
    }

    void createCulturalContent(String textInfo, String url, String img, Stage stage) {
        CulturalContent culturalContent = new CulturalContent(1, img, textInfo, url, this.route);
        dao.saveCulturalContent(route, culturalContent);
        stage.close();
    }

    @FXML
    void handleAddCulturalContent(ActionEvent event) {
        if (infoTextBox.getText().isBlank()) {
            errorLabel.setVisible(true);
            errorLabel.setText("ERROR! Text Information is empty!");
        } else if (urlTextField.getText().isBlank()) {
            errorLabel.setVisible(true);
            errorLabel.setText("ERROR! URL is empty!");
        } else {
            if (validateURL(urlTextField.getText())) {
                errorLabel.setVisible(false);
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                createCulturalContent(infoTextBox.getText(), urlTextField.getText(), "/assets/Icon.png", stage);
            } else {
                errorLabel.setVisible(true);
                errorLabel.setText("ERROR! Invalid URL");
            }
        }

    }

    @Override
    public String getFxmlFile() {
        return "/fxml/addCulturalContent.fxml";
    }

    @Override
    public String getTitle() {
        return "Add Cultural Content";
    }

    @Override
    public Screen getScreenId() {
        return Screen.ADD_CULTURAL_CONTENT;
    }
}
