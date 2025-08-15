package ui;

public class DetailedViewController extends ScreenController {

    public DetailedViewController(MainController mainController) {
        super(mainController);
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/end.fxml";
    }

    @Override
    public String getTitle() {
        return "End Screen";
    }
}

