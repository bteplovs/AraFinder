package data.repository;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.Statements;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.sql2o.Connection;
import org.sql2o.ResultSetHandler;
import org.sql2o.Sql2o;
import org.sql2o.Sql2oException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DatabaseManager {

    private static final Logger logger = LogManager.getLogger(DatabaseManager.class);


    private final Sql2o sql2o;

    public DatabaseManager() {
        this(getDatabasePath());
    }

    public DatabaseManager(String url) {

        this.sql2o = new Sql2o(url, null, null);

        logger.debug("Database url: {}", url);

        if (!checkDatabaseExists(url)) {
            logger.info("Creating new database");
            createDatabaseFile(url);
        }
    }

    public Sql2o getSql2o() {
        return sql2o;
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
        return "jdbc:sqlite:" + jarDir.getParentFile() + "/database.db";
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
        try (java.sql.Connection conn = DriverManager.getConnection(url)) {
            if (conn != null) {
                java.sql.DatabaseMetaData meta = conn.getMetaData();
                logger.info("A new database has been created. The driver name is {}", meta.getDriverName());
            }
        } catch (SQLException e) {
            logger.error("Error creating new database file url:{}", url);
            logger.error(e);
        }
    }


    /**
     * Executes an SQL statement.
     *
     * <h1>WARNING:</h1>
     * This method executes SQL directly. You should not use format strings or string concatenation
     * to generate the SQL string, as this can lead to SQL injection. For queries with dynamic values, use the safe
     * parameterized version: {@link #runSql(String, Map)}
     *
     * @param sql the SQL statement to be executed
     * @throws IllegalArgumentException if the SQL string is null, empty.
     * @throws Sql2oException           if a database access error occurs or the SQL statement is invalid
     */
    public void runSql(String sql) throws Sql2oException, IllegalArgumentException {
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL statement must not be null or empty");
        }
        try (Connection conn = getSql2o().open()) {
            conn.createQuery(sql).executeUpdate();
        } catch (Sql2oException e) {
            logger.error("Error executing SQL: {}", sql, e);
            throw e;
        }
    }

    /**
     * Executes a parameterized SQL statement using Sql2o.
     *
     * <p>This method is the recommended and safe way to execute SQL queries, as it uses parameter
     * binding to prevent SQL injection attacks. The SQL string should contain named placeholders
     * (e.g., {@code :param}) for each parameter.</p>
     *
     * @param sql        the SQL statement to be executed, with named placeholders
     * @param parameters map of parameter names to values
     * @throws IllegalArgumentException if the SQL string is null or empty
     * @throws Sql2oException           if a database access error occurs or the SQL statement is invalid
     */
    public void runSql(String sql, Map<String, Object> parameters) throws Sql2oException, IllegalArgumentException {
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL statement must not be null or empty");
        }

        try (Connection conn = getSql2o().open()) {
            var query = conn.createQuery(sql);
            parameters.forEach(query::addParameter);
            query.executeUpdate();
        } catch (Sql2oException e) {
            logger.error("Error executing parameterized SQL: {} with params: {}", sql, parameters, e);
            throw e;
        }
    }

    /**
     * Executes a SQL statement in batch mode using Sql2o.
     * Each entry in the batchParameters list represents one set of named parameters to be bound to the SQL statement.
     *
     * @param sql             the SQL statement to execute, with named parameters (e.g., ":paramName")
     * @param batchParameters a list of maps, each map containing parameter names and their corresponding values for one batch execution
     * @throws Sql2oException           if a database access error occurs or the SQL statement is invalid
     * @throws IllegalArgumentException if the SQL statement is null or empty
     */
    public void runBatchedSql(String sql, List<Map<String, Object>> batchParameters) throws Sql2oException, IllegalArgumentException {
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL statement must not be null or empty");
        }
        try (Connection conn = getSql2o().beginTransaction()) {
            var query = conn.createQuery(sql);

            for (Map<String, Object> parameters : batchParameters) {
                parameters.forEach(query::addParameter);
                query.addToBatch();
            }

            query.executeBatch();
            conn.commit();
        }
    }

    /**
     * Executes a SQL query and maps the result set to a list of objects using the provided {@link ResultSetHandler}.
     *
     * @param <T>              The type of objects being created.
     * @param sql              the SQL statement to be executed, with named parameters (e.g., ":paramName")
     * @param parameters       map of parameter names to values (note parameters should exist in sql statement)
     * @param resultSetHandler A {@link ResultSetHandler<T>} for mapping result set to object.
     * @return A {@link List}  of mapped objects of type {@code T}, or an empty list if the query returns no results.
     * @throws Sql2oException           if a database access error occurs or the SQL statement is invalid
     * @throws IllegalArgumentException if the SQL string is null or empty
     */
    public <T> List<T> querySql(String sql, Map<String, Object> parameters, ResultSetHandler<T> resultSetHandler) throws Sql2oException, IllegalArgumentException {
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL statement must not be null or empty");
        }

        try (Connection conn = getSql2o().open()) {
            var query = conn.createQuery(sql);
            parameters.forEach(query::addParameter);
            return query.executeAndFetch(resultSetHandler);
        }
    }


    /**
     * Executes sql statements from file.<br>
     * Statements are executed in order as a single transaction.
     *
     * @param filename the SQL file name (relative to {@code /resources/sql/})
     * @throws IOException    if there is an error reading the SQL file
     * @throws Sql2oException if there is an error executing the SQL statements or managing the transaction
     */
    public void runSqlFromFile(String filename) throws IOException, Sql2oException {

        try (InputStream is = Objects.requireNonNull(getClass().getClassLoader().getResourceAsStream("sql/" + filename))) {

            String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            Statements statements = CCJSqlParserUtil.parseStatements(sql);

            try (Connection conn = getSql2o().beginTransaction()) {

                for (Statement statement : statements.getStatements()) {
                    String stmtSql = statement.toString().trim();
                    if (!stmtSql.isEmpty()) {
                        // Execute each statement
                        conn.createQuery(stmtSql).executeUpdate();
                    }
                }

                conn.commit();
            }

        } catch (Sql2oException | JSQLParserException e) {
            throw new Sql2oException(e);
        }
    }

    /**
     * Checks if a given table in the database is empty (i.e., has zero rows).
     *
     * @param tableName the name of the table to check
     * @return {@code true} if the table is empty, {@code false} otherwise
     * @throws Sql2oException if a database access error occurs
     */
    public boolean isTableEmpty(String tableName) throws Sql2oException {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Connection conn = getSql2o().open()) {
            Integer count = conn.createQuery(sql).executeScalar(Integer.class);
            return count == 0;
        }
    }

}
