package data.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;

public class DatabaseManager {

    private static final Logger logger = LogManager.getLogger(DatabaseManager.class);

    private final String url;

    public DatabaseManager() {
        // Todo: add functionality to set db url from param (for testing)
        this.url = getDatabasePath();

        if (!checkDatabaseExists(this.url)) {
            logger.info("Database does not exist: " + this.url);
            logger.info("Creating new database");
            createDatabaseFile(this.url);
        }
    }


    /**
     * Gets the database filepath
     * @return path as a string
     */
    private String getDatabasePath() {
        String path = DatabaseManager.class.getProtectionDomain().getCodeSource().getLocation().getPath();
        path = URLDecoder.decode(path, StandardCharsets.UTF_8);

        File jarDir = new File(path);
        return "jdbc:sqlite:"+jarDir.getParentFile()+"/exampleDatabase.db";
    }

    private boolean checkDatabaseExists(String url) {
        File database = new File(url.substring(13));
        return database.exists();
    }

    public Connection connect(){
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(this.url);
        } catch (SQLException e) {
            logger.error(e.getMessage());
        }
        return conn;
    }

    private void createDatabaseFile(String url){
        try (Connection conn = DriverManager.getConnection(url)) {
            if (conn != null) {
                DatabaseMetaData meta = conn.getMetaData();
                String metaDriverLog = String.format("A new database has been created. The driver name is %s", meta.getDriverName());
                logger.info(metaDriverLog);
            }
        } catch (SQLException e) {
            logger.error("Error creating new database file url:{}", url);
            logger.error(e);
        }
    }


}
