package ui;

import com.sun.javafx.webkit.WebConsoleListener;
import data.filter.CampsiteFilterBuilder;
import data.filter.HutFilterBuilder;
import data.filter.WalkingRouteFilterBuilder;
import data.model.Campsite;
import data.model.Hut;
import data.model.MapPoint;
import data.model.WalkingRoute;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;
import org.apache.logging.log4j.LogManager;
import org.controlsfx.control.CheckListView;
import org.controlsfx.control.PopOver;
import org.jetbrains.annotations.NotNull;
import ui.utils.DebounceChangeListener;
import ui.utils.JavaScriptBridge;
import ui.utils.PopOverBuilder;

/** The controller for the map screen */
public class MapController extends ScreenController {

    private static final Logger logger = Logger.getLogger(MapController.class.getName());

    private final CampsiteFilterBuilder campsiteFilterBuilder = new CampsiteFilterBuilder();
    private final HutFilterBuilder hutFilterBuilder = new HutFilterBuilder();
    private final WalkingRouteFilterBuilder walkingRouteFilterBuilder = new WalkingRouteFilterBuilder();

    @FXML private WebView webView;
    @FXML private TextField searchTextField;
    @FXML private Button typeButton;

    private WebEngine webEngine;
    private JavaScriptBridge javaScriptBridge;
    private JSObject javaScriptConnector;

    // spotless:off
    private final Map<String, Supplier<List<? extends MapPoint>>> pointFetchers = Map.of(
            "Hut", () -> getNavigationManager().getHutDao().get(hutFilterBuilder.build()),
            "Campsite", () -> getNavigationManager().getCampsiteDao().get(campsiteFilterBuilder.build()),
            "Walks", () -> getNavigationManager().getWalkingRouteDao().get(walkingRouteFilterBuilder.build())
    );
    // spotless:on

    ObservableList<String> visibleTypes = FXCollections.observableArrayList(pointFetchers.keySet());

    @FXML
    private void initialize() {
        webEngine = webView.getEngine();
        webEngine.setJavaScriptEnabled(true);

        javaScriptBridge = new JavaScriptBridge(getNavigationManager());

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
                            }
                        });

        searchTextField
                .textProperty()
                .addListener(
                        new DebounceChangeListener<String>() {
                            @Override
                            public void onChanged(String value) {
                                clearMap();
                                campsiteFilterBuilder.textQuery(value);
                                hutFilterBuilder.textQuery(value);
                                walkingRouteFilterBuilder.textQuery(value);
                                addPoints();
                            }
                        });

        visibleTypes.addListener(
                (ListChangeListener<String>)
                        change -> {
                            logger.info("changed type");
                            clearMap();
                            addPoints();
                        });

        initialiseTypeList();
    }

    private void initialiseMap() {
        javaScriptConnector.call("initMap");
        addPoints();
    }

    private void addPoints() {
        visibleTypes.forEach(type -> pointFetchers.get(type).get().forEach(this::addPoint));
    }

    private <T extends MapPoint> void addPoint(@NotNull T point) {
        String type =
                switch (point) {
                    case Hut _h -> "HUT";
                    case Campsite _c -> "CAMPSITE";
                    case WalkingRoute _r -> "WALKING_ROUTE";
                    default ->
                            throw new IllegalArgumentException(
                                    "Unknown point type: " + point.getName());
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
        CheckListView<String> checkListView = new CheckListView<>();
        checkListView.setItems(FXCollections.observableArrayList(pointFetchers.keySet()));
        checkListView.getCheckModel().checkAll();

        PopOver popOver =
                PopOverBuilder.create()
                        .withTitle("Visible Types")
                        .withWidth(200)
                        .withHeight(200)
                        .withContent(checkListView)
                        .withActionButton(
                                "Apply",
                                e ->
                                        visibleTypes.setAll(
                                                checkListView.getCheckModel().getCheckedItems()))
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
