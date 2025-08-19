package ui;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;

public class ExploreController extends ScreenController {


    @FXML
    private TextField searchBar;

    @FXML
    private VBox dataScrollPane;

    public ExploreController() {
    }


    @FXML
    private void initialize() {
        populateWalkingRoutes();

        searchBar.textProperty().addListener((observable, oldValue, newValue) -> {
            System.out.println(newValue);
            populateWalkingRoutes(newValue);
        });
    }

    /**
     * Populates the scroll pane with walking routes that match the specified filter criteria.
     * Clears the current scroll pane.
     *
     * @param filterText text used filter walking routes by name
     */
    private void populateWalkingRoutes(String filterText) {
        dataScrollPane.getChildren().clear(); // clear children

    }

    /**
     * Populates the scroll pane with all available walking routes.
     * This is a convenience method that calls {@link #populateWalkingRoutes(String)}
     */
    private void populateWalkingRoutes() {
        populateWalkingRoutes("");
    }


    @Override
    public String getFxmlFile() {
        return "/fxml/explore.fxml";
    }

    @Override
    public String getTitle() {
        return "Explore";
    }

}
