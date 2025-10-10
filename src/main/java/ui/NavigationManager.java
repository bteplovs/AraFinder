package ui;


import data.SummarizationHelper;
import data.dao.SqlDao;
import data.dao.builder.*;
import data.model.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

public class NavigationManager extends BorderPane {

    private static final Logger logger = LogManager.getLogger(NavigationManager.class);

    Stage stage;

    SqlDao<Campsite, @NotNull CampsiteBuilder> campsiteDao;
    SqlDao<Hut, @NotNull HutBuilder> hutDao;
    SqlDao<WalkingRoute, @NotNull WalkingRouteBuilder> walkingRouteDao;
    SqlDao<Trip, @NotNull TripBuilder> tripDao;
    SqlDao<CulturalContent, @NotNull CulturalContentBuilder> culturalContentDao;

    ScreenController currentScreen;

    List<ScreenChangeListener> screenChangeListeners;
    SummarizationHelper summarizationHelper;

    private final Stack<ScreenController> history = new Stack<>();

    public NavigationManager(Stage stage) {
        super();
        this.stage = stage;
        this.screenChangeListeners = new ArrayList<>();
    }

    public SqlDao<Campsite, @NotNull CampsiteBuilder> getCampsiteDao() {
        return campsiteDao;
    }

    public SqlDao<Hut, @NotNull HutBuilder> getHutDao() {
        return hutDao;
    }

    public SqlDao<WalkingRoute, @NotNull WalkingRouteBuilder> getWalkingRouteDao() {
        return walkingRouteDao;
    }

    public SqlDao<Trip, @NotNull TripBuilder> getTripDao() {
        return tripDao;
    }

    public SqlDao<CulturalContent, @NotNull CulturalContentBuilder> getCulturalContentDao() {
        return culturalContentDao;
    }

    public void setCampsiteDao(SqlDao<Campsite, @NotNull CampsiteBuilder> dao) {
        campsiteDao = dao;
    }

    public void setHutDao(SqlDao<Hut, @NotNull HutBuilder> dao) {
        hutDao = dao;
    }

    public void setWalkingRouteDao(SqlDao<WalkingRoute, @NotNull WalkingRouteBuilder> dao) {
        walkingRouteDao = dao;
    }

    public void setTripDao(SqlDao<Trip, @NotNull TripBuilder> dao) {
        tripDao = dao;
    }

    public void setCulturalContentDao(
            SqlDao<CulturalContent, @NotNull CulturalContentBuilder> dao) {
        culturalContentDao = dao;
    }

    public void setSummarizationHelper(SummarizationHelper summarizationHelper) {
        this.summarizationHelper = summarizationHelper;
    }

    public SummarizationHelper getSummarizationHelper() {
        return this.summarizationHelper;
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

            // set the title and content
            Parent loadScreen = loader.load();
            stage.setTitle(screenController.getTitle());
            this.setCenter(loadScreen);
            stage.show();

            updateHistory(screenController);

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

    /**
     * Updates the navigation history stack with the provided {@link ScreenController}.
     *
     * @param screenController the current screen
     */
    private void updateHistory(ScreenController screenController) {
        if (screenController.getScreenId().isBasePage()) {
            this.history.clear();
        }
        if (history.isEmpty() || history.peek().getScreenId() != screenController.getScreenId()) {
            this.history.push(screenController);
        }
    }

    public void navigateToPreviousScreen() {
        history.pop(); // remove the screen we are on
        setScreen(history.pop());
    }

    public ScreenController getCurrentScreen() {
        return currentScreen;
    }
}
