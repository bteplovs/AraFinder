package ui.utils;

import data.model.WalkingRoute;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.WKTToGeoJson;
import ui.DetailedViewController;
import ui.NavigationManager;

/**
 *  A bridge class that allows JavaScript code running in a WebView to call Java methods.
 */
public class JavaScriptBridge {

    private static final Logger logger = LogManager.getLogger(JavaScriptBridge.class);

    NavigationManager navigationManager;

    public JavaScriptBridge(NavigationManager navigationManager) {
        this.navigationManager = navigationManager;
    }

    public String getWalkingRouteGeoJson(int routeId) {
        WalkingRoute walkingRoute = navigationManager.getWalkingRouteDao().getById(routeId);
        if (walkingRoute == null) {
            return null;
        }
        return WKTToGeoJson.convert(walkingRoute.getRoute(), null);
    }

    public void navigateToWalkingRoute(int routeId) {
        navigationManager.setScreen(
                new DetailedViewController(
                        navigationManager.getWalkingRouteDao().getById(routeId)));
    }

    public void navigateToCampsite(int campsiteId) {
        navigationManager.setScreen(
                new DetailedViewController(navigationManager.getCampsiteDao().getById(campsiteId)));
    }

    public void navigateToHut(int hutId) {
        navigationManager.setScreen(
                new DetailedViewController(navigationManager.getHutDao().getById(hutId)));
    }
}
