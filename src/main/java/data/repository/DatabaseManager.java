package data.repository;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statements;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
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
     * Executes an SQL statement.
     *
     * <h1>WARNING:</h1>
     * This method executes SQL directly. You should not use format strings or string concatenation
     * to generate the SQL string, as this can lead to SQL injection. Instead, use the overloaded
     * version of this method to pass arguments in.
     *
     * @param sql the SQL statement to be executed
     * @throws IllegalArgumentException if the SQL string is null, empty.
     * @throws SQLException             if a database access error occurs or the SQL statement is invalid
     */
    public void runSql(String sql) throws SQLException, IllegalArgumentException {
        // empty or null sql statement
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL statement must not be null or empty");
        }

        try (Connection conn = this.connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.execute();
        }
    }

    /**
     * Executes a parameterized SQL statement using a prepared statement.
     *
     * <p>This method is the recommended and safe way to execute SQL queries, as it uses parameter
     * binding to prevent SQL injection attacks. The SQL string should contain placeholders (e.g., {@code ?})
     * for each parameter, which will be safely substituted by the provided arguments.</p>
     *
     * @param sql  the SQL statement to be executed, with {@code ?} placeholders for parameters
     * @param args the parameters to bind to the SQL statement
     * @throws IllegalArgumentException if the SQL string is null, empty, or if the number of arguments does not match
     *                                  the number of SQL placeholders
     * @throws SQLException             if a database access error occurs or the SQL statement is invalid
     */
    public void runSql(String sql, Object... args) throws SQLException, IllegalArgumentException {
        // empty or null sql statement
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL statement must not be null or empty");
        }

        // incorrect num of args
        if (args.length != (int) sql.chars().filter(ch -> ch == '?').count()) {
            throw new IllegalArgumentException("SQL argument count mismatch");
        }

        try (Connection conn = this.connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < args.length; i++) {
                stmt.setObject(i + 1, args[i]); // JDBC uses 1-based indexing
            }

            stmt.execute();
        }
    }


    /**
     * Executes sql statements from file.<br>
     * Each statement <b>must end with a semicolon</b>. Statements are executed in order
     * as a single transaction.
     *
     * @param filename the SQL file name (relative to {@code /resources/sql/})
     */
    public void runSqlFromFile(String filename) throws IOException, SQLException, IllegalArgumentException {

        // declare conn here because we are using transactions and may need to rollback in the event of an error.
        Connection conn = null;

        try (InputStream is=Objects.requireNonNull(getClass().getResourceAsStream("/sql/" + filename))) {

            conn =this.connect();

            String sql = new String(is.readAllBytes(),StandardCharsets.UTF_8);
            Statements statements = CCJSqlParserUtil.parseStatements(sql);

            // use a transaction
            conn.setAutoCommit(false);

            for (var stmt : statements.getStatements()) {
                try (PreparedStatement ps = conn.prepareStatement(stmt.toString())) {
                    ps.executeUpdate();
                }
            }

            conn.commit();
        } catch ( SQLException | JSQLParserException e) {
            if (conn != null) {
                try {
                    conn.rollback();  // Rollback only on error
                } catch (SQLException rollbackEx) {
                    // Optionally log rollback failure here
                }
            }
            throw new SQLException(e);  // Rethrow original exception wrapped in SQLException
        } finally {
            if (conn != null) {
                try {
                    conn.close();  // Always close connection
                } catch (SQLException closeEx) {
                    // Optionally log connection close failure here
                }
            }
        }
    }
}
