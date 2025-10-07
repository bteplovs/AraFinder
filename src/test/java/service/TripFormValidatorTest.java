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
    TripFormValidator tripFormValidator = new TripFormValidator(nameErrorLabel);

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
}
