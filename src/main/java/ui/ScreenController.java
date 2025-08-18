package ui;

public abstract class ScreenController {

    private NavigationManager navigationManager;

    public void setNavigationManager(NavigationManager navigationManager) {
        this.navigationManager = navigationManager;
    }

    public NavigationManager getScreensController() {
        return navigationManager;
    }

    public abstract String getFxmlFile();

    public abstract String getTitle();

}
