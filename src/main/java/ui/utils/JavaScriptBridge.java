package ui.utils;

import data.Dao;
import data.model.WalkingRoute;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.WKTToGeoJson;

/**
 *  A bridge class that allows JavaScript code running in a WebView to call Java methods.
 */
public class JavaScriptBridge {

    private static final Logger logger = LogManager.getLogger(JavaScriptBridge.class);

    private static Dao dao;

    public JavaScriptBridge(Dao dao) {
        this.dao = dao;
    }

    public void printPoint(Double latitude, Double longitude) {
        logger.info("Point: " + latitude + ", " + longitude);
    }

    public String getWalkingRouteGeoJson(int routeId) {
        // TODO: REPLACE WITH NEW DAO
        WalkingRoute walkingRoute =
                dao.getWalkingRoutes(null).stream()
                        .filter(walkingRoute1 -> walkingRoute1.getObjectId() == routeId)
                        .findFirst()
                        .orElse(null);
        if (walkingRoute == null) {
            return null;
        }
        return WKTToGeoJson.convert(walkingRoute.getRoute(), null);
    }
}
