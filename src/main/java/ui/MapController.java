package ui;

import com.sun.javafx.webkit.WebConsoleListener;
import javafx.fxml.FXML;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;


import java.util.logging.Logger;

public class MapController extends ScreenController{

    private static final Logger logger = Logger.getLogger(MapController.class.getName());

    @FXML
    private WebView webView;
    private WebEngine webEngine;


    @FXML
    private void initialize() {
        webEngine = webView.getEngine();
        webEngine.setJavaScriptEnabled(true);

        webEngine.load(getClass().getClassLoader().getResource("html/map.html").toExternalForm());


    }


    @Override
    public String getFxmlFile() {
        return "/fxml/map.fxml";
    }

    @Override
    public String getTitle() {
        return "Map";
    }

    @Override
    public Screen getScreenId() {
        return Screen.MAP;
    }
}
