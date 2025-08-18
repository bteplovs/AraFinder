package ui;

public abstract class ScreenController {

    private ScreensController screensController;

    public void setScreenParent(ScreensController screensController) {
        this.screensController = screensController;
    }

    public ScreensController getScreensController() {
        return screensController;
    }

    public abstract String getFxmlFile();

    public abstract String getTitle();

}
