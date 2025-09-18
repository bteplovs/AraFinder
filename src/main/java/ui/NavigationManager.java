package ui;

import data.Dao;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

public class NavigationManager extends BorderPane {

    private static final Logger logger = LogManager.getLogger(NavigationManager.class);

    Stage stage;
    Dao dao;

    Boolean navIsVisible;
    ScreenController currentScreen;

    public NavigationManager(Stage stage) {
        super();
        this.stage = stage;
    }

    public void setDao(Dao dao) {
        this.dao = dao;
    }

    public Dao getDao() { return dao; }

    public void setScreen(ScreenController screenController) {
        this.currentScreen=screenController;
        try {
            FXMLLoader Loader = new FXMLLoader(getClass().getResource(screenController.getFxmlFile()));

            // set controller
            Loader.setControllerFactory(param -> screenController);
            screenController.setNavigationManager(this);
            screenController.setDao(this.getDao());

            // set the title and content
            Parent loadScreen = Loader.load();
            stage.setTitle(screenController.getTitle());
            this.setCenter(loadScreen);
            stage.show();
        } catch (Exception e) {
            logger.error("Failed to load screen",e);
        }
    }

    public void setSideNavIsVisible(boolean isVisible) {
        this.navIsVisible = isVisible;
        if (isVisible) {
            try {
                FXMLLoader Loader = new FXMLLoader(getClass().getResource("/fxml/sideNav.fxml"));
                Loader.setControllerFactory(param -> new SideNavController(this));
                Parent loadNav = Loader.load();
                this.setLeft(loadNav);
            } catch (IOException e) {
                logger.error("Failed to load sideNav",e);
            }
        } else {
            this.setLeft(null);
        }
    }

    public void openAnnoyingPopupWindow(ScreenController screenController) {
        try {
            FXMLLoader Loader = new FXMLLoader(getClass().getResource(screenController.getFxmlFile()));

            // set controller
            Loader.setControllerFactory(param -> screenController);
            screenController.setNavigationManager(this);
            screenController.setDao(this.getDao());

            // set the title and content
            var newStage = new Stage();
            newStage.setWidth(700);
            newStage.setScene(new Scene(Loader.load()));
            newStage.setTitle(screenController.getTitle());
            newStage.show();
        } catch (Exception e) {
            logger.error("Failed to load screen",e);
        }
    }

    public ScreenController getCurrentScreen() {
        return currentScreen;
    }
}
