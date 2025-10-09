package ui;

import static ui.Screen.UPLOAD;

import data.model.Campsite;
import data.model.Hut;
import data.model.MapPoint;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.stage.FileChooser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.xlsximporter.XlsxImporter;
import service.xlsximporter.parsers.CampsiteRowParser;
import service.xlsximporter.parsers.HutRowParser;

/** The controller for the external data upload screen */
public class DataUploadController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(DataUploadController.class);

    @FXML private Button selectDataButton;

    @FXML private Button saveDataButton;

    @FXML private ChoiceBox<DataUploadType> dataUploadTypeChoiceBox;

    @FXML private Label rowsFoundLabel;

    private enum DataUploadType {
        HUT {
            @Override
            public String toString() {
                return "Hut";
            }
        },
        CAMPSITES {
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
        dataUploadTypeChoiceBox.setItems(
                FXCollections.observableArrayList(DataUploadType.values()));
        dataUploadTypeChoiceBox.getSelectionModel().selectFirst();

        selectDataButton.setOnAction(
                e -> {
                    disableDataUploadTypeChoiceBox();

                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Select a file to be uploaded");

                    FileChooser.ExtensionFilter fileExtensionFilter =
                            new FileChooser.ExtensionFilter("Xlsx Files", "*.xlsx");

                    fileChooser.getExtensionFilters().add(fileExtensionFilter);
                    File selectedFile = fileChooser.showOpenDialog(null);

                    if (selectedFile != null) {
                        importDataFile(selectedFile);
                    } else {
                        reset();
                    }
                });

        // credit to
        // https://stackoverflow.com/questions/32534113/javafx-drag-and-drop-a-file-into-a-program
        selectDataButton.setOnDragOver(
                event -> {
                    if (event.getGestureSource() != selectDataButton
                            && event.getDragboard().hasFiles()) {
                        event.acceptTransferModes(TransferMode.COPY);
                    }
                    event.consume();
                });

        selectDataButton.setOnDragDropped(
                event -> {
                    Dragboard db = event.getDragboard();
                    boolean success = false;

                    if (db.hasFiles()) {
                        File file = db.getFiles().get(0);
                        importDataFile(file);
                        success = true;
                    }

                    event.setDropCompleted(success);
                    event.consume();
                });

        saveDataButton.setOnAction(
                event -> {
                    handleSaveData();
                    reset();
                });
    }

    /**
     * Imports a data file
     *
     * @param file the file where the data is being uploaded from
     */
    private void importDataFile(File file) {
        try {
            List<? extends MapPoint> newData = processInputFile(file);
            if (newData != null && !newData.isEmpty()) {
                data.addAll(newData);
                logger.info("Successfully loaded {} items", newData.size());
                setRowsFoundLabel(newData.size());
                disableSelectDataButton();
                disableDataUploadTypeChoiceBox();
                enableSaveButton();
            } else {
                alertError("No valid data found in file");
                reset();
            }
        } catch (IOException error) {
            alertError("Error processing file: " + error.getMessage());
            reset();
        }
    }

    /**
     * Processes the given file and extracts a list of data points based on the current
     * {@link DataUploadType} selected in the {@code dataUploadTypeChoiceBox}.
     * If the type is {@code CAMPSITES}, this method will parse the file into a list of
     * {@link Campsite} objects. If the type is {@code HUT}, it will parse into a list of
     * {@link Hut} objects. Both result types extend {@link MapPoint}.
     *
     * @param file the file to be processed (must be a valid XLSX file corresponding to the
     *             selected {@link DataUploadType})
     * @return a list of parsed data objects ({@code List<Campsite>} or {@code List<Hut>}),
     * or {@code null} if no matching {@link DataUploadType} is set
     * @throws IOException if there is an error reading the file
     */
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

    /**
     * Takes the data saved in {@code data} and uses the dao to save it
     */
    private void handleSaveData() {
        if (dataUploadTypeChoiceBox.getValue() == DataUploadType.CAMPSITES) {
            List<Campsite> campsites =
                    data.stream()
                            .filter(item -> item instanceof Campsite)
                            .map((item) -> (Campsite) item)
                            .collect(Collectors.toList());
            if (!campsites.isEmpty() && campsites.size() == data.size()) {
                getNavigationManager().getCampsiteDao().createAll(campsites);
                logger.info("Successfully saved {} campsites", campsites.size());
                successPopup("Successfully saved " + campsites.size() + " campsites");
            }
        } else if (dataUploadTypeChoiceBox.getValue() == DataUploadType.HUT) {
            List<Hut> huts =
                    data.stream()
                            .filter(item -> item instanceof Hut)
                            .map((item) -> (Hut) item)
                            .toList();
            if (!huts.isEmpty() && huts.size() == data.size()) {
                getNavigationManager().getHutDao().createAll(huts);
                logger.info("Successfully saved {} huts", huts.size());
                successPopup("Successfully saved " + huts.size() + " huts");
            }
        }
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

    private void disableSelectDataButton() {
        selectDataButton.setDisable(true);
    }

    private void enableSelectDataButton() {
        selectDataButton.setDisable(false);
    }

    /**
     * Popup for error
     *
     * @param message the error message
     */
    private void alertError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(message);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Popup for success
     *
     * @param message the success message
     */
    private void successPopup(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void reset() {
        enableDataUploadTypeChoiceBox();
        enableSelectDataButton();
        disableSaveButton();
        rowsFoundLabel.setText("");
        data.clear();
    }

    @FXML
    public void goBackAction() {
        getNavigationManager().navigateToPreviousScreen();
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
