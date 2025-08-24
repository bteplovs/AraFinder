package ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import org.apache.logging.log4j.core.appender.db.jdbc.ColumnConfig;

public class WelcomeController extends ScreenController {

    @FXML
    private Label araFinderText;
    @FXML
    private Button continueButton;
    @FXML
    private ImageView hikingImageView;
    @FXML
    private ImageView iconImageView;
    @FXML
    private GridPane welcomeGridPane;

    @FXML
    private void initialize() {

        /*
        // Add column constraints
        ColumnConstraints columnConstraints1 = new ColumnConstraints();
        columnConstraints1.setPercentWidth(80);
        columnConstraints1.setHgrow(Priority.ALWAYS);

        ColumnConstraints columnConstraints2 = new ColumnConstraints();
        columnConstraints2.setPercentWidth(20);
        columnConstraints1.setHgrow(Priority.ALWAYS);

        // Add row constraints
        RowConstraints rowConstraints1 = new RowConstraints();
        rowConstraints1.setPercentHeight(50);
        rowConstraints1.setVgrow(Priority.ALWAYS);

        RowConstraints rowConstraints2 = new RowConstraints();
        rowConstraints2.setPercentHeight(50);
        rowConstraints2.setVgrow(Priority.ALWAYS);


        // Set grid-pane column and row constraints
        welcomeGridPane.getColumnConstraints().addAll(columnConstraints1, columnConstraints2);
        welcomeGridPane.getRowConstraints().addAll(rowConstraints1, rowConstraints2);

         */

        hikingImageView.setPreserveRatio(true);
        hikingImageView.fitWidthProperty().bind(welcomeGridPane.widthProperty().multiply(0.7));
        hikingImageView.fitHeightProperty().bind(welcomeGridPane.heightProperty().multiply(0.7));
        iconImageView.setPreserveRatio(true);


    }

    @FXML
    private void onContinueButtonClicked() {
        getScreensController().setScreen(new ExploreController());
        getScreensController().setSideNavIsVisible(true);
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/welcome.fxml";
    }

    @Override
    public String getTitle() {
        return "WELCOME";
    }
}
