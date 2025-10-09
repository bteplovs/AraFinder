package ui.utils;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Builder;
import org.controlsfx.control.PopOver;

/**
 * A builder class for creating customized PopOver components with JavaFX.
 */
public class PopOverBuilder implements Builder<PopOver> {

    private String title;
    private String description;
    private Node content;

    private String actionButtonText;
    private EventHandler<ActionEvent> actionEvent;

    private PopOver.ArrowLocation arrowLocation = PopOver.ArrowLocation.TOP_LEFT;
    private double arrowSize = 0; // hidden by default
    private double width = 100; // default width 100
    private double height = -1; // We want it to grow by default
    private double arrowIndent = 0; // We want it to grow by default
    private boolean isDetachable = false; // We want it to grow by default

    /**
     * Sets the title text for the PopOver header.
     *
     * @param title the title text to display; if null, defaults to "PopOver"
     * @return this builder instance for method chaining
     */
    public PopOverBuilder withTitle(String title) {
        this.title = title;
        return this;
    }

    /**
     * Sets the description text displayed below the title.
     *
     * @param description the description text to display; if null, no description is shown
     * @return this builder instance for method chaining
     */
    public PopOverBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    /**
     * Sets the main content node for the PopOver body.
     *
     * @param content the JavaFX Node to display as the main content
     * @return this builder instance for method chaining
     */
    public PopOverBuilder withContent(Node content) {
        this.content = content;
        return this;
    }

    /**
     * Configures an action button in the PopOver footer.
     * <br>
     * When clicked, the action button will execute the provided event handler
     * and then automatically hide the PopOver.
     *
     * @param actionButtonText the text to display on the action button
     * @param actionEvent      the event handler to execute when the button is clicked
     * @return this builder instance for method chaining
     */
    public PopOverBuilder withActionButton(
            String actionButtonText, EventHandler<ActionEvent> actionEvent) {
        this.actionButtonText = actionButtonText;
        this.actionEvent = actionEvent;
        return this;
    }

    /**
     * Sets the arrow location for the PopOver.
     *
     * @param location the arrow location from {@link PopOver.ArrowLocation}
     * @return this builder instance for method chaining
     */
    public PopOverBuilder withArrowLocation(PopOver.ArrowLocation location) {
        this.arrowLocation = location;
        return this;
    }

    /**
     * Sets the preferred width of the PopOver. Default is 100.
     *
     * @param width the preferred width in pixels; use -1 for auto-sizing
     * @return this builder instance for method chaining
     */
    public PopOverBuilder withWidth(double width) {
        this.width = width;
        return this;
    }

    /**
     * Sets the preferred height of the PopOver. Default is -1.
     *
     * @param height the preferred height in pixels; use -1 for auto-sizing
     * @return this builder instance for method chaining
     */
    public PopOverBuilder withHeight(double height) {
        this.height = height;
        return this;
    }

    /**
     * Sets the size of the PopOver arrow.
     *
     * @param arrowSize the arrow size in pixels; use 0 to hide the arrow
     * @return this builder instance for method chaining
     */
    public PopOverBuilder withArrowSize(double arrowSize) {
        this.arrowSize = arrowSize;
        return this;
    }

    /**
     * Sets the arrow indent of the PopOver
     *
     * @param arrowIndent the arrow indent size in pixels;
     * @return this builder instance for method chaining
     */
    public PopOverBuilder withArrowIndent(double arrowIndent) {
        this.arrowIndent = arrowIndent;
        return this;
    }

    /**
     * Sets if the PopOver is detachable
     *
     * @param detachable boolean
     * @return this builder instance for method chaining
     */
    public PopOverBuilder withDetachable(boolean detachable) {
        this.isDetachable = detachable;
        return this;
    }

    /**
     * Creates a new PopOverBuilder instance.
     *
     * @return a new PopOverBuilder instance
     */
    public static PopOverBuilder create() {
        return new PopOverBuilder();
    }

    /**
     * Creates the header section of the PopOver containing title and description.
     * <br>
     * The header includes a bold title label and an optional description label
     * with text wrapping enabled.
     *
     * @return a VBox containing the header components
     */
    private Node makeHeader() {
        VBox popOverHeader = new VBox();

        // set title
        Label popOverTitle = new Label(title == null ? "PopOver" : title);
        popOverTitle.setStyle("-fx-font-weight: bold;");
        popOverHeader.getChildren().add(popOverTitle);

        // Set description
        if (description != null) {
            Label popOverDescription = new Label(description);
            popOverDescription.setWrapText(true);
            popOverHeader.getChildren().add(popOverDescription);
        }

        return popOverHeader;
    }

    /**
     * Creates the footer section of the PopOver containing action buttons.
     * <br>
     * The footer always includes a "Cancel" button that hides the PopOver.
     * If an action button is configured, it appears on the right side of the footer.
     *
     * @param popOver the PopOver instance being built, used for hiding functionality
     * @return an HBox containing the footer buttons
     */
    private Node makeFooter(PopOver popOver) {
        HBox popOverFooter = new HBox();

        Button popOverFooterCancelButton = new Button("Cancel");
        popOverFooterCancelButton.setOnAction(
                event -> {
                    popOver.hide();
                });

        popOverFooter.getChildren().add(popOverFooterCancelButton);

        if (actionButtonText != null && !actionButtonText.isEmpty() && actionEvent != null) {
            // spacer
            Pane popOverFooterSpacer = new Pane();
            HBox.setHgrow(popOverFooterSpacer, Priority.ALWAYS);

            Button popOverFooterActionButton = new Button(actionButtonText);
            popOverFooterActionButton.setOnAction(
                    event -> {
                        actionEvent.handle(event);
                        popOver.hide();
                    });
            popOverFooterActionButton.getStyleClass().add("footer-action-button");

            popOverFooter.getChildren().addAll(popOverFooterSpacer, popOverFooterActionButton);
        }

        popOverFooter.setAlignment(Pos.BOTTOM_CENTER);
        VBox.setVgrow(popOverFooter, Priority.ALWAYS);

        return popOverFooter;
    }

    /**
     * Builds and returns a configured PopOver instance.
     * <br>
     * Creates a PopOver with the specified configuration including arrow location,
     * size, content layout, and styling. The PopOver structure consists of:
     * <ul>
     *   <li>Header with title and optional description</li>
     *   <li>Main content area with the provided content node</li>
     *   <li>Footer with Cancel and optional action button</li>
     * </ul>
     *
     * @return a fully configured PopOver instance ready for display
     */
    @Override
    public PopOver build() {
        PopOver popOver = new PopOver();

        popOver.setArrowLocation(arrowLocation);
        popOver.setArrowIndent(arrowIndent);
        popOver.setDetachable(isDetachable);
        popOver.setArrowSize(arrowSize);

        VBox popOverContentVBox = new VBox();

        popOverContentVBox.getStyleClass().add("popover-content-box");
        popOverContentVBox.setPrefWidth(width);
        popOverContentVBox.setPrefHeight(height);
        popOverContentVBox.setPadding(new Insets(10));
        popOverContentVBox.setSpacing(10);

        // Make header
        Node popOverHeader = makeHeader();
        popOverHeader.getStyleClass().add("popover-header");

        // Footer
        Node popOverFooter = makeFooter(popOver);
        popOverFooter.getStyleClass().add("popover-footer");

        popOverContentVBox.getChildren().addAll(popOverHeader, content, popOverFooter);

        popOver.setContentNode(popOverContentVBox);

        return popOver;
    }
}
