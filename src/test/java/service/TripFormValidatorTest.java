package service;

import javafx.application.Platform;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ui.utils.TripFormValidator;

import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

public class TripFormValidatorTest {

    Label nameErrorLabel = new Label();
    Label dateErrorLabel = new Label();
    TripFormValidator tripFormValidator = new TripFormValidator(nameErrorLabel, dateErrorLabel);

    TextField nameField;
    LocalDate start;
    LocalDate end;

    @BeforeAll
    static void initToolkit() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(latch::countDown);
        latch.await();
    }

    @Test
    @DisplayName("Trip name is valid when non-empty")
    void testValidTripName() {
        nameField = new TextField("My trip");
        assertTrue(tripFormValidator.validateTripName(nameField));
        assertEquals("Valid name", nameErrorLabel.getText());
    }

    @Test
    @DisplayName("Trip name is invalid when empty")
    void testInvalidTripName() {
        nameField = new TextField("");
        assertFalse(tripFormValidator.validateTripName(nameField));
        assertEquals("Name cannot be empty", nameErrorLabel.getText());
    }

    @Test
    @DisplayName("Date range is valid when end is after start")
    void testValidDateRange() {
        start = LocalDate.of(2025, 10, 7);
        end = LocalDate.of(2025, 10, 10);
        assertTrue(tripFormValidator.validateDates(start, end));
        assertEquals("Valid dates", dateErrorLabel.getText());
    }

    @Test
    @DisplayName("Date range is invalid when end is before start")
    void testInvalidDateRange() {
        start = LocalDate.of(2025, 10, 7);
        end = LocalDate.of(1990, 1, 1);
        assertFalse(tripFormValidator.validateDates(start, end));
        assertEquals("Invalid date range", dateErrorLabel.getText());
    }

    @Test
    @DisplayName("Form validity depends on both name and date validity")
    void testFormOverallValidity() {
        nameField = new TextField("My trip");
        start = LocalDate.of(2025, 10, 7);
        end = LocalDate.of(1990, 1, 1);
        assertFalse(tripFormValidator.isFormValid(nameField, start, end));

        end = LocalDate.of(2025, 10, 10);
        assertTrue(tripFormValidator.isFormValid(nameField, start, end));

        nameField.setText("");
        assertFalse(tripFormValidator.isFormValid(nameField, start, end));
    }
}
