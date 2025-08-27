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

    public DatabaseManager(){
        this(getDatabasePath());
    }
    public DatabaseManager(String url) {
        this.url = url;

        logger.debug("Database url: {}", this.url);

        if (!checkDatabaseExists(this.url)) {
            logger.info("Creating new database");
            createDatabaseFile(this.url);

            // Todo: Remove this (just temporary code for now to test connection and executing sql)
            logger.info("Creating Point table");
            runSql("CREATE TABLE IF NOT EXISTS point "
                    + "(id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "name VARCHAR(255) NOT NULL, "
                    + "latitude DOUBLE NOT NULL, "
                    + "longitude DOUBLE NOT NULL); "
            );
        }
    }


    /**
     * Gets the database filepath
     *
     * @return path as a string
     */
    private static String getDatabasePath() {
        String path = DatabaseManager.class.getProtectionDomain().getCodeSource().getLocation().getPath();
        path = URLDecoder.decode(path, StandardCharsets.UTF_8);

        File jarDir = new File(path);
        return "jdbc:sqlite:" + jarDir.getParentFile() + "/exampleDatabase.db";
    }

    /**
     * checks if the database exists
     *
     * @param url the url of the database.
     */
    private static boolean checkDatabaseExists(String url) {
        File database = new File(url.substring(13));
        return database.exists();
    }


    /**
     * Creates database file
     *
     * @param url where the file will be created.
     */
    private static void createDatabaseFile(String url) {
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

    /**
     * returns a new connection
     *
     * @return a new {@link Connection}
     */
    public Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(this.url);
        } catch (SQLException e) {
            logger.error(e.getMessage());
        }
        return conn;
    }

    /**
     * Executes sql statement.
     *
     * @param sql the statement to be executed.
     */
    public void runSql(String sql) {
        try (Connection conn = this.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
