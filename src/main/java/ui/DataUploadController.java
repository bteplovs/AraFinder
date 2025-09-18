package ui;

import data.Campsite;
import data.Hut;
import data.MapPoint;
import data.WalkingRoute;
import importer.XlsxImporter;
import importer.parsers.CampsiteRowParser;
import importer.parsers.HutRowParser;
import importer.parsers.WalkingRouteRowParser;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static ui.Screen.UPLOAD;

public class DataUploadController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(DataUploadController.class);


    @FXML
    private Button selectDataButton;

    @FXML
    private Button saveDataButton;

    @FXML
    private ChoiceBox<DataUploadType> dataUploadTypeChoiceBox;

    @FXML
    private Label rowsFoundLabel;

    private enum DataUploadType {
        HUT {
            @Override
            public String toString() {
                return "Hut";
            }
        }, CAMPSITES {
            @Override
            public String toString() {
                return "Campsites";
            }
        }
    }

    private List<MapPoint> data;

    public DataUploadController() {
        this.data = new ArrayList<>();
    }

    public void initialize() {
        dataUploadTypeChoiceBox.setItems(FXCollections.observableArrayList(DataUploadType.values()));
        dataUploadTypeChoiceBox.getSelectionModel().selectFirst();

        selectDataButton.setOnAction(e -> {
            disableDataUploadTypeChoiceBox();

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select a file to be uploaded");

            FileChooser.ExtensionFilter fileExtensionFilter = new FileChooser.ExtensionFilter("Xlsx Files", "*.xlsx");

            fileChooser.getExtensionFilters().add(fileExtensionFilter);

            File selectedFile = fileChooser.showOpenDialog(null);

            if (selectedFile != null) {
                try {
                    List<? extends MapPoint> newData = processInputFile(selectedFile);
                    if (newData != null && !newData.isEmpty()) {
                        data.addAll(newData);
                        logger.info("Successfully loaded " + newData.size() + " items");
                        setRowsFoundLabel(newData.size());
                        enableSaveButton();
                    } else {
                        alertError("No data found in file");
                        reset();
                    }
                } catch (IOException error) {
                    alertError("Error processing file: " + error.getMessage());
                    reset();
                }
            }
        });

        saveDataButton.setOnAction(event -> {
            if (dataUploadTypeChoiceBox.getValue() == DataUploadType.CAMPSITES) {
                List<Campsite> campsites = data.stream().filter(item -> item instanceof Campsite).map((item) -> (Campsite) item).collect(Collectors.toList());
                if (!campsites.isEmpty() && campsites.size() == data.size()) {
                    getDao().saveCampsites(campsites);
                    logger.info("Successfully saved " + campsites.size() + " items");
                    successPopup("Successfully saved " + campsites.size() + " campsites");
                }
            } else if (dataUploadTypeChoiceBox.getValue() == DataUploadType.HUT) {
                List<Hut> huts = data.stream().filter(item -> item instanceof Hut).map((item) -> (Hut) item).toList();
                if (!huts.isEmpty() && huts.size() == data.size()) {
                    getDao().saveHuts(huts);
                    logger.info("Successfully saved " + huts.size() + " items");
                    successPopup("Successfully saved " + huts.size() + " huts");
                }
            }
            reset();
        });
    }


    private List<? extends MapPoint> processInputFile(File file) throws IOException {
        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            if (dataUploadTypeChoiceBox.getValue() == DataUploadType.CAMPSITES) {
                XlsxImporter<Campsite> xlsxImporter = new XlsxImporter<>(new CampsiteRowParser());
                return xlsxImporter.importFromStream(fileInputStream);
            } else if (dataUploadTypeChoiceBox.getValue() == DataUploadType.HUT) {
                XlsxImporter<Hut> xlsxImporter = new XlsxImporter<>(new HutRowParser());
                return xlsxImporter.importFromStream(fileInputStream);
            }
        }
        return null;
    }

    private void disableDataUploadTypeChoiceBox() {
        dataUploadTypeChoiceBox.setDisable(true);
    }

    private void enableDataUploadTypeChoiceBox() {
        dataUploadTypeChoiceBox.setDisable(false);
    }

    private void disableSaveButton() {
        saveDataButton.setDisable(true);
    }

    private void enableSaveButton() {
        saveDataButton.setDisable(false);
    }

    private void setRowsFoundLabel(int rowsFound) {
        rowsFoundLabel.setText(String.format("%d valid rows found", rowsFound));
    }

    private void alertError(String error) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(error);
        alert.setContentText(error);
        alert.showAndWait();
    }

    private void successPopup(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void reset(){
        enableDataUploadTypeChoiceBox();
        disableSaveButton();
        rowsFoundLabel.setText("");
        data.clear();
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/dataUpload.fxml";
    }

    @Override
    public String getTitle() {
        return "Upload";
    }

    @Override
    public Screen getScreenId() {
        return UPLOAD;
    }
}
