package ui.utils;

import java.awt.Desktop;
import java.io.File;
import java.net.URI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Helpers for opening files and uris in external applications.
 * The opening happens on a separate thread to avoid stalling the application.
 * */
public class ExternalURIHandler {
    private static final Logger logger = LogManager.getLogger(ExternalURIHandler.class);

    /** Open the specified file in a users default handler for that file type. */
    public static void openFile(String path) {
        if (!Desktop.isDesktopSupported())
            logger.warn("Desktop is not supported! Cannot open file.");
        new OpenFileThread(new File(path)).start();
    }

    /** Open the specified URI in a users default browser. */
    public static void openWebpage(String uri) {
        if (!Desktop.isDesktopSupported())
            logger.warn("Desktop is not supported! Cannot open webpage.");
        URI parsed;
        try {
            parsed = URI.create(uri);
        } catch (Exception e) {
            logger.error("Malformed URI: {}", uri, e);
            return;
        }
        new OpenURIThread(parsed).start();
    }

    /** A thread that opens a file in the users default application for that type and does not prevent the app from closing */
    private static class OpenFileThread extends Thread {
        private final File file;

        private OpenFileThread(File file) {
            setDaemon(true);
            this.file = file;
        }

        @Override
        public void run() {
            try {
                Desktop.getDesktop().open(file);
            } catch (Exception e) {
                logger.error("Failed to open File: ", e);
            }
        }
    }

    /** A thread that opens a uri in the users default browser and does not prevent the app from closing */
    private static class OpenURIThread extends Thread {
        private final URI uri;

        private OpenURIThread(URI uri) {
            setDaemon(true);
            this.uri = uri;
        }

        @Override
        public void run() {
            try {
                Desktop.getDesktop().browse(uri);
            } catch (Exception e) {
                logger.error("Failed to open URI: ", e);
            }
        }
    }
}
