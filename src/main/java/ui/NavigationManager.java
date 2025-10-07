package ui;

import data.Dao;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import data.dao.SqlDao;
import data.dao.builder.*;
import data.model.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class NavigationManager extends BorderPane {

    private static final Logger logger = LogManager.getLogger(NavigationManager.class);

    Stage stage;
    @Deprecated Dao dao;

    SqlDao<Campsite, CampsiteBuilder> campsiteDao;
    SqlDao<Hut, HutBuilder> hutDao;
    SqlDao<WalkingRoute, WalkingRouteBuilder> walkingRouteDao;
    SqlDao<Trip, TripBuilder> tripDao;
    SqlDao<CulturalContent, CulturalContentBuilder> culturalContentDao;

    ScreenController currentScreen;

    List<ScreenChangeListener> screenChangeListeners;

    public NavigationManager(Stage stage) {
        super();
        this.stage = stage;
        this.screenChangeListeners = new ArrayList<>();
    }

    @Deprecated
    public void setDao(Dao dao) {
        this.dao = dao;
    }

    @Deprecated
    public Dao getDao() {
        return dao;
    }

    public SqlDao<Campsite, CampsiteBuilder> getCampsiteDao() {
        return campsiteDao;
    }

    public SqlDao<Hut, HutBuilder> getHutDao() {
        return hutDao;
    }

    public SqlDao<WalkingRoute, WalkingRouteBuilder> getWalkingRouteDao() {
        return walkingRouteDao;
    }

    public SqlDao<Trip, TripBuilder> getTripDao() {
        return tripDao;
    }

    public SqlDao<CulturalContent, CulturalContentBuilder> getCulturalContentDao() {
        return culturalContentDao;
    }

    public void setCampsiteDao(SqlDao<Campsite, CampsiteBuilder> dao) {
        campsiteDao = dao;
        ;
    }

    public void setHutDao(SqlDao<Hut, HutBuilder> dao) {
        hutDao = dao;
    }

    public void setWalkingRouteDao(SqlDao<WalkingRoute, WalkingRouteBuilder> dao) {
        walkingRouteDao = dao;
    }

    public void setTripDao(SqlDao<Trip, TripBuilder> dao) {
        tripDao = dao;
    }

    public void setCulturalContentDao(SqlDao<CulturalContent, CulturalContentBuilder> dao) {
        culturalContentDao = dao;
    }

    /**
     * Adds the navigation listener
     * @param listener a {@link ScreenChangeListener} to be added
     */
    public void addScreenChangeListener(ScreenChangeListener listener) {
        screenChangeListeners.add(listener);
    }

    /**
     * Removes the navigation listener
     * @param listener a {@link ScreenChangeListener} to be removed
     */
    public void removeScreenChangeListener(ScreenChangeListener listener) {
        screenChangeListeners.remove(listener);
    }

    /**
     * @param screenController the current screen that will be displayed in the center portion of the window
     */
    public void setScreen(ScreenController screenController) {
        this.currentScreen = screenController;
        try {
            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource(screenController.getFxmlFile()));

            // set controller
            loader.setControllerFactory(param -> screenController);
            screenController.setNavigationManager(this);
            screenController.setDao(this.getDao());

            // set the title and content
            Parent loadScreen = loader.load();
            stage.setTitle(screenController.getTitle());
            this.setCenter(loadScreen);
            stage.show();

            for (ScreenChangeListener screenChangeListener : screenChangeListeners) {
                screenChangeListener.onScreenChanged();
            }
        } catch (Exception e) {
            logger.error("Failed to load screen", e);
        }
    }

    /**
     * Sets the visibility of the navigation
     * @param isVisible if {@code true} then nav is shown hidden otherwise
     */
    public void setSideNavIsVisible(boolean isVisible) {
        if (isVisible) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/sideNav.fxml"));
                SideNavController sideNavController = new SideNavController(this);
                loader.setControllerFactory(param -> sideNavController);
                Parent loadNav = loader.load();
                this.setLeft(loadNav);
                addScreenChangeListener(sideNavController);
            } catch (IOException e) {
                logger.error("Failed to load sideNav", e);
            }
        } else {
            this.setLeft(null);
        }
    }

    public void openPopupWindow(ScreenController screenController) {
        try {
            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource(screenController.getFxmlFile()));

            // set controller
            loader.setControllerFactory(param -> screenController);
            screenController.setNavigationManager(this);
            screenController.setDao(this.getDao());

            // set the title and content
            var newStage = new Stage();
            newStage.setWidth(700);
            newStage.setScene(new Scene(loader.load()));
            newStage.setTitle(screenController.getTitle());
            newStage.show();
        } catch (Exception e) {
            logger.error("Failed to load screen", e);
        }
    }

    public ScreenController getCurrentScreen() {
        return currentScreen;
    }
}
