package ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ui.utils.TripFormValidator;

public class GearItemFormController {

    @FXML private TextField itemNameTextField;
    @FXML private Label errorNameLabel;
    @FXML private Button saveButton;

    private String result;
    private TripFormValidator validator;

    @FXML
    private void initialize() {
        validator = new TripFormValidator(errorNameLabel);

        itemNameTextField
                .textProperty()
                .addListener(
                        (obs, oldVal, newVal) -> {
                            validator.validateName(itemNameTextField);
                            updateSaveButtonState();
                        });

        validator.validateName(itemNameTextField);
        updateSaveButtonState();
    }

    @FXML
    private void handleSave() {
        String name = itemNameTextField.getText().trim();

        if (name.isEmpty()) {
            validator.validateName(itemNameTextField);
            return;
        }

        result = name;

        Stage stage = (Stage) itemNameTextField.getScene().getWindow();
        stage.close();
    }

    /**
     * updates the save button between active/inactive depending on the filled in fields
     */
    private void updateSaveButtonState() {
        saveButton.setDisable(!validator.isFormValid(itemNameTextField));
    }

    public String getResult() {
        return result;
    }
}
