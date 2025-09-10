package ui;

public class CulturalCardController extends ScreenController {


    @Override
    public String getFxmlFile() {
        return "/fxml/moreDetails.fxml";
    }

    @Override
    public String getTitle() {
        return "Cultural Content";
    }

    @Override
    public Screen getScreenId() {
        return Screen.CULTURAL_CARD;
    }
}
