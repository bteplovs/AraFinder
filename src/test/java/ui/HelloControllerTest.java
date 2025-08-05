package ui;

import javafx.embed.swing.JFXPanel;
import javafx.scene.control.Label;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HelloControllerTest {

    private HelloController controller;
    private Label label;

    @BeforeAll
    static void initToolkit() {
        // Initializes the JavaFX toolkit so we can manipulate Nodes off-screen
        new JFXPanel();
    }

    @BeforeEach
    void setUp() {
        controller = new HelloController();
        label = new Label();

        // Simulate @FXML injection
        controller.welcomeText = label;
    }



    @Test
    void onHelloButtonClickedSetsWelcome() {
        controller.onHelloButtonClick();
        assertEquals("Welcome to JavaFX Application!",
                label.getText(),
                "Clicking the button should set the welcome text");
    }

    @Test
    void multipleHelloClicksDoNotChangeBeyondWelcome() {
        controller.onHelloButtonClick();
        controller.onHelloButtonClick();
        assertEquals("Welcome to JavaFX Application!",
                label.getText(),
                "Subsequent clicks should still leave the same welcome text");
    }

    @Test
    void welcomeTextFieldIsInjected() {
        assertNotNull(controller.welcomeText,
                "The welcomeText field must be injected (not null) before use");
    }

    @Test
    void welcomeTextIsInjected() {
        String testLabel = "Welcome to my JavaFX Application!";
        label.setText(testLabel);

        assertEquals(testLabel, label.getText(), "Label text should be injected");

    }


    @Test
    void assertEmojisWork() {
        assertDoesNotThrow(() -> label.setText("☺️"),
                "Setting labels to emojis should not throw errors");
        assertEquals(2, label.getText().length(),
                "The emoji being tested has two characters that make it up, due to Java being UTF8 based");
        assertEquals("☺️", label.getText(),
                "The text should not of changed");
    }

    @Test
    void onHelloButtonClickDoesNotThrow() {
        assertDoesNotThrow(() -> controller.onHelloButtonClick(),
                "Handler should never throw, even if it's called multiple times");
    }

    @Test
    void initialWelcomeTextIsEmpty() {
        // Newly created Label has empty text
        assertEquals("", label.getText(),
                "Label should start out empty");
    }


}
