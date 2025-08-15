package ui;

public abstract class ScreenController {

    private final MainController mainController;

    public ScreenController(MainController mainController) {
        this.mainController = mainController;
    }

    public abstract String getFxmlFile();

    public abstract String getTitle();

    public MainController getMainController() {
        return mainController;
    }
}
