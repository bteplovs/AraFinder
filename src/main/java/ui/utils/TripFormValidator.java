package ui.utils;

import javafx.scene.control.*;
import java.time.LocalDate;

public class TripFormValidator {

    private final Label nameErrorLabel;
    private final Label dateErrorLabel;

    public TripFormValidator(Label nameErrorLabel, Label dateErrorLabel) {
        this.nameErrorLabel = nameErrorLabel;
        this.dateErrorLabel = dateErrorLabel;
    }

    public boolean isFormValid(TextField nameField, LocalDate start, LocalDate end) {
        return validateTripName(nameField) && validateDates(start, end);
    }

    public boolean validateTripName(TextField nameField) {
        String name = nameField.getText().trim();
        boolean valid = !name.isEmpty();
        nameField.setStyle(valid ? "-fx-text-box-border: green;" : "-fx-text-box-border: red;");
        nameErrorLabel.setText(valid ? "Valid name" : "Name cannot be empty");
        nameErrorLabel.setStyle("-fx-text-fill: " + (valid ? "green;" : "red;"));
        return valid;
    }

    public boolean validateDates(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) {
            // potentially remove before with gemsfx datepicker
            dateErrorLabel.setText("Invalid date range");
            dateErrorLabel.setStyle("-fx-text-fill: red;");
            return false;
        }
        dateErrorLabel.setText("Valid dates");
        dateErrorLabel.setStyle("-fx-text-fill: green;");
        return true;
    }
}
