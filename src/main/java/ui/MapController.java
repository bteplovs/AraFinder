package ui;

import com.sun.javafx.webkit.WebConsoleListener;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;
import ui.utils.JavaScriptBridge;


import java.util.logging.Logger;

/** The controller for the map screen */
public class MapController extends ScreenController{

    private static final Logger logger = Logger.getLogger(MapController.class.getName());

    @FXML
    private WebView webView;
    private WebEngine webEngine;

    private JavaScriptBridge javaScriptBridge;

    private JSObject javaScriptConnector;


    @FXML
    private void initialize() {
        webEngine = webView.getEngine();
        webEngine.setJavaScriptEnabled(true);

        javaScriptBridge = new JavaScriptBridge(getDao());

        webEngine.load(getClass().getClassLoader().getResource("html/map.html").toExternalForm());

        // setup so console.log is outputted from the logger.
        WebConsoleListener.setDefaultListener((view, message, lineNumber, sourceId) ->
                logger.info(String.format("Map WebView console log line: %d, message : %s", lineNumber, message)));

        webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                // Uses the window inside the web engine to set the javaSxript bridge to allow methods to be called from another fucntion
                JSObject window = (JSObject) webEngine.executeScript("window");
                window.setMember("javaScriptBridge", javaScriptBridge);

                javaScriptConnector = (JSObject) webEngine.executeScript("jsConnector");


                // initialize map
               javaScriptConnector.call("initMap");
                javaScriptConnector.call("addMarker",1,"a","a",-43.5231413,172.5799474);
            }
        });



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
