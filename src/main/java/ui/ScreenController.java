package ui;

import data.Dao;
import javafx.fxml.FXML;

/**
 * Abstract base class for all screen controllers in the UI layer.
 * Provides a reference to the NavigationManager for navigating between screens
 * and defines the contract for obtaining the FXML file and screen title.
 */
public abstract class ScreenController {

    private NavigationManager navigationManager;
    private Dao dao;

    /**
     * Sets the {@link NavigationManager} instance associated with this controller.
     *
     * @param navigationManager a {@link NavigationManager} instance
     */
    public void setNavigationManager(NavigationManager navigationManager) {
        this.navigationManager = navigationManager;
    }

    /**
     * Returns the {@link NavigationManager} instance associated with this controller.
     *  @return {@link NavigationManager}
     */
    public NavigationManager getNavigationManager() {
        return navigationManager;
    }

    /**
     * Sets he {@link Dao} instance to be used.
     * @param dao a {@link Dao} instance
     */
    public void setDao(Dao dao) {
        this.dao = dao;
    }

    /**
     * Returns the {@link Dao} instance used by the controller
     * @return {@link Dao}
     */
    public Dao getDao() { return dao; }

    /**
     * Returns the path to the FXML file associated with this screen.
     *
     * @return the path to the FXML file from the root of the resources folder
     */
    public abstract String getFxmlFile();

    /**
     * Returns the title of the screen.
     *
     * @return the screen title
     */
    public abstract String getTitle();

    /**
     * Returns the id of the screen
     * Provides a unique identifier for each screen.
     * @return {@link Screen} of the screen
     */
    public abstract Screen getScreenId();
}
