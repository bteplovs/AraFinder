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


    public PopOverBuilder withTitle(String title) {
        this.title = title;
        return this;
    }

    public PopOverBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public PopOverBuilder withContent(Node content) {
        this.content = content;
        return this;
    }

    public PopOverBuilder withActionButton(String actionButtonText, EventHandler<ActionEvent> actionEvent) {
        this.actionButtonText = actionButtonText;
        this.actionEvent = actionEvent;
        return this;
    }


    public PopOverBuilder withArrowLocation(PopOver.ArrowLocation location) {
        this.arrowLocation = location;
        return this;
    }

    public PopOverBuilder withWidth(double width) {
        this.width = width;
        return this;
    }

    public PopOverBuilder withHeight(double height) {
        this.height = height;
        return this;
    }


    public PopOverBuilder withArrowSize(double arrowSize) {
        this.arrowSize = arrowSize;
        return this;
    }


    public static PopOverBuilder create() {
        return new PopOverBuilder();
    }


    private Node makeHeader(PopOver popOver) {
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

    private Node makeFooter(PopOver popOver) {
        HBox popOverFooter = new HBox();

        Button popOverFooterCancelButton = new Button("Cancel");
        popOverFooterCancelButton.setOnAction(event -> {
            popOver.hide();
        });

        popOverFooter.getChildren().add(popOverFooterCancelButton);


        if (actionButtonText != null && !actionButtonText.isEmpty() && actionEvent != null) {
            // spacer
            Pane popOverFooterSpacer = new Pane();
            HBox.setHgrow(popOverFooterSpacer, Priority.ALWAYS);


            Button popOverFooterActionButton = new Button(actionButtonText);
            popOverFooterActionButton.setOnAction(event -> {
                actionEvent.handle(event);
                popOver.hide();
            });

            popOverFooter.getChildren().addAll(popOverFooterSpacer, popOverFooterActionButton);
        }


        popOverFooter.setAlignment(Pos.BOTTOM_CENTER);
        VBox.setVgrow(popOverFooter, Priority.ALWAYS);

        return popOverFooter;
    }

    @Override
    public PopOver build() {
        PopOver popOver = new PopOver();

        popOver.setArrowLocation(arrowLocation);
        popOver.setArrowSize(arrowSize);

        VBox popOverContentVBox = new VBox();

        popOverContentVBox.setPrefWidth(width);
        popOverContentVBox.setPrefHeight(height);
        popOverContentVBox.setPadding(new Insets(10));
        popOverContentVBox.setSpacing(10);

        // Make header
        Node popOverHeader = makeHeader(popOver);

        // Footer
        Node popOverFooter = makeFooter(popOver);

        popOverContentVBox.getChildren().addAll(popOverHeader, content, popOverFooter);

        popOver.setContentNode(popOverContentVBox);

        return popOver;
    }
}
