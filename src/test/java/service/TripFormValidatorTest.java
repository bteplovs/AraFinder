package service;

import static org.junit.jupiter.api.Assertions.*;

import javafx.embed.swing.JFXPanel;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ui.utils.TripFormValidator;

public class TripFormValidatorTest {

    Label nameErrorLabel = new Label();
    TripFormValidator tripFormValidator = new TripFormValidator(nameErrorLabel);
    TextField nameField;

    @BeforeAll
    static void initToolkit() {
        new JFXPanel();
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
