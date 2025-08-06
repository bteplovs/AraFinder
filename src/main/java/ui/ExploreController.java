package ui;

import data.DataService;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

public class ExploreController {

    private final DataService dataService;

    @FXML
    private TextField searchBar;

    @FXML
    private VBox dataScrollPane;


    /**
     * @param dataService – The DataService instance to be used
     */
    public ExploreController(DataService dataService) {
        this.dataService = dataService;
    }

    @FXML
    private void initialize() {

        searchBar.textProperty().addListener((observable, oldValue, newValue) -> {
            System.out.println(newValue);
        });

        dataScrollPane.getChildren().clear(); // clear children


        dataService.getWalkingRouteDao().getAll().forEach((walkingRoute) -> {
            Pane dataElement = new VBox();

            dataElement.setPadding(new Insets(10));

            Label nameLabel = new Label(walkingRoute.getName());
            nameLabel.setFont(new Font(20));

            dataElement.getChildren().addAll(
                    nameLabel,
                    new Label(String.format(walkingRoute.getDescription()))
            );


            Separator horizontalSeparator = new Separator(Orientation.HORIZONTAL);

            dataScrollPane.getChildren().addAll(dataElement, horizontalSeparator);
        });
    }
}
