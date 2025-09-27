package ui.utils;

import data.Dao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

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
}
