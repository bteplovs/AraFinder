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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ExploreController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(ExploreController.class);

    private final DataService dataService;

    @FXML
    private TextField searchBar;

    @FXML
    private VBox dataScrollPane;

    public ExploreController() {
        dataService = new DataService();
    }


    @FXML
    private void initialize() {
        populateWalkingRoutes();

        searchBar.textProperty().addListener((observable, oldValue, newValue) -> {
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

        dataService.getWalkingRouteDao().getAll().stream().filter(walkingRoute -> walkingRoute.getName().toLowerCase().startsWith(filterText.toLowerCase())).forEach((walkingRoute) -> {
            Pane dataElement = new VBox();

            dataElement.setPadding(new Insets(10));

            Label nameLabel = new Label(walkingRoute.getName());
            nameLabel.setFont(new Font(20));

            Label descriptionLabel = new Label(walkingRoute.getDescription());

            descriptionLabel.setWrapText(true);
            descriptionLabel.setMaxWidth(Region.USE_PREF_SIZE);

            dataElement.getChildren().addAll(nameLabel, descriptionLabel);

            Separator horizontalSeparator = new Separator(Orientation.HORIZONTAL);

            dataScrollPane.getChildren().addAll(dataElement, horizontalSeparator);
        });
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
