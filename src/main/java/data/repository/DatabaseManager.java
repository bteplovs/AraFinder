package data.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Objects;

public class DatabaseManager {

    private static final Logger logger = LogManager.getLogger(DatabaseManager.class);

    private final String url;

    public DatabaseManager() {
        this(getDatabasePath());
    }

    public DatabaseManager(String url) {
        this.url = url;

        logger.debug("Database url: {}", this.url);

        if (!checkDatabaseExists(this.url)) {
            logger.info("Creating new database");
            createDatabaseFile(this.url);

            logger.info("Creating Point table");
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
                logger.info("A new database has been created. The driver name is {}", meta.getDriverName());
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
        try (Connection conn = this.connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Executes sql statements from file.<br>
     * Each statement <b>must end with a semicolon</b>. Statements are executed in order
     * as a single transaction.
     *
     * @param filename the SQL file name (relative to {@code /resources/sql/})
     */
    public void runSqlFromFile(String filename) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream("/sql/" + filename)))); Connection conn = this.connect()) {

            // use a transaction
            conn.setAutoCommit(false);

            StringBuilder content = new StringBuilder();

            String line;
            while ((line = br.readLine()) != null) {
                line = line.replaceAll("--.*$", "").trim();

                if (line.isEmpty() ) continue;


                content.append(line).append(" ");

                // we reached the end of the query
                if (line.endsWith(";")) {
                    String query = content
                            .toString()
                            .replaceAll("/\\*.*?\\*/", "")                  // remove multiline comments
                            .replaceAll("\\s+", " ")                        // normalize all whitespace
                            .trim();
                    if (query.isEmpty()) continue;
                    try (PreparedStatement ps = conn.prepareStatement(query)) {
                        ps.executeUpdate();
                        content.setLength(0); // clear query
                    }
                }
            }

            conn.commit();
        } catch (IOException e) {
            logger.warn(e.getMessage());
        } catch (SQLException e) {
            logger.error(e.getMessage());
        }
    }
}
