package ui;

import com.sun.javafx.webkit.WebConsoleListener;
import data.model.Campsite;
import data.model.Hut;
import data.model.MapPoint;
import data.model.WalkingRoute;
import filter.FilterParameters;
import filter.FilterParametersBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;
import org.controlsfx.control.CheckListView;
import org.controlsfx.control.PopOver;
import ui.utils.DebounceChangeListener;
import ui.utils.JavaScriptBridge;
import ui.utils.PopOverBuilder;

/** The controller for the map screen */
public class MapController extends ScreenController {

    private static final Logger logger = Logger.getLogger(MapController.class.getName());

    private final FilterParametersBuilder filterParametersBuilder = new FilterParametersBuilder();

    @FXML private WebView webView;
    @FXML private TextField searchTextField;
    @FXML private Button typeButton;

    private WebEngine webEngine;

    private JavaScriptBridge javaScriptBridge;

    private JSObject javaScriptConnector;

    public enum Type {
        HUT,
        CAMPSITE,
        WALKING_ROUTE,
    }

    List<Type> visibleTypes = Arrays.asList(Type.values());

    @FXML
    private void initialize() {
        webEngine = webView.getEngine();
        webEngine.setJavaScriptEnabled(true);

        javaScriptBridge = new JavaScriptBridge(getDao());

        webEngine.load(getClass().getClassLoader().getResource("html/map.html").toExternalForm());

        // setup so console.log is outputted from the logger.
        WebConsoleListener.setDefaultListener(
                (view, message, lineNumber, sourceId) ->
                        logger.info(
                                String.format(
                                        "Map WebView console log line: %d, message : %s",
                                        lineNumber, message)));

        webEngine
                .getLoadWorker()
                .stateProperty()
                .addListener(
                        (obs, oldState, newState) -> {
                            if (newState == Worker.State.SUCCEEDED) {
                                JSObject window = (JSObject) webEngine.executeScript("window");
                                window.setMember("javaScriptBridge", javaScriptBridge);

                                javaScriptConnector =
                                        (JSObject) webEngine.executeScript("jsConnector");

                                // initialize map
                                initialiseMap();
                                initialiseTypeList();
                            }
                        });

        searchTextField
                .textProperty()
                .addListener(
                        new DebounceChangeListener<String>() {
                            @Override
                            public void onChanged(String value) {

                                clearMap();
                                filterParametersBuilder.textQuery(value);
                                addPoints();
                            }
                        });
    }

    private void initialiseMap() {
        javaScriptConnector.call("initMap");
        addPoints();
    }

    private void addPoints() {
        FilterParameters fp = filterParametersBuilder.build();

        if (visibleTypes.contains(Type.HUT)) {
            getDao().getHuts(fp).forEach(this::addPoint);
        }
        if (visibleTypes.contains(Type.CAMPSITE)) {
            getDao().getCampsites(fp).forEach(this::addPoint);
        }
        if (visibleTypes.contains(Type.WALKING_ROUTE)) {
            getDao().getWalkingRoutes(fp).forEach(this::addPoint);
        }
    }

    private <T extends MapPoint> void addPoint(T point) {
        String type =
                switch (point) {
                    case Hut hut -> "HUT";
                    case Campsite campsite -> "CAMPSITE";
                    case WalkingRoute walkingRoute -> "WALKING_ROUTE"; // your route type

                    case null, default ->
                            throw new IllegalArgumentException(
                                    "Unknown point type: " + point.getClass().getName());
                };
        javaScriptConnector.call(
                "addMarker",
                point.getObjectId(),
                type,
                point.getName(),
                point.getLocation().getLatitude(),
                point.getLocation().getLongitude(),
                point.getMapIcon(),
                point.getRegion(),
                point.getThumbnail());
    }

    private void clearMap() {
        javaScriptConnector.call("clearMap");
    }

    private void initialiseTypeList() {
        CheckListView<Type> checkListView = new CheckListView<>();
        checkListView.setItems(FXCollections.observableArrayList(Type.values()));
        checkListView.getCheckModel().checkAll();

        PopOver popOver =
                PopOverBuilder.create()
                        .withTitle("Visible Types")
                        .withWidth(200)
                        .withHeight(200)
                        .withContent(checkListView)
                        .withActionButton(
                                "Apply",
                                actionEvent -> {
                                    visibleTypes = checkListView.getCheckModel().getCheckedItems();
                                    clearMap();
                                    addPoints();
                                })
                        .build();

        // spotless:off
        typeButton
                .onActionProperty()
                .set(event -> {
                            Platform.runLater(
                                    () -> {
                                        // Put it 5px below the bottom of the button
                                        Bounds bounds = typeButton.localToScreen(typeButton.getBoundsInLocal());
                                        popOver.show(typeButton, bounds.getMinX(), bounds.getMaxY() + 5);
                                    });
                        });
        // spotless:on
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
