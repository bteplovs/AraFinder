package ui.utils;

import javafx.scene.control.*;
import java.time.LocalDate;

/**
 * Validates the required fields in the create trip form
 */
public class TripFormValidator {

    private final Label nameErrorLabel;

    public TripFormValidator(Label nameErrorLabel) {
        this.nameErrorLabel = nameErrorLabel;
    }

    public boolean isFormValid(TextField nameField) {
        return validateTripName(nameField);
    }

    public boolean validateTripName(TextField nameField) {
        String name = nameField.getText().trim();
        boolean valid = !name.isEmpty();
        nameField.setStyle(valid ? "-fx-text-box-border: green;" : "-fx-text-box-border: red;");
        nameErrorLabel.setText(valid ? "Valid name" : "Name cannot be empty");
        nameErrorLabel.setStyle("-fx-text-fill: " + (valid ? "green;" : "red;"));
        return valid;
    }
}
