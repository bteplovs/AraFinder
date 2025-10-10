package data;

import data.repository.DatabaseManager;
import java.util.List;
import java.util.Map;
import org.sql2o.ResultSetHandler;

/**
 * A helper for summarizing the distinct values of some columns of data in the database.
 */
public class SummarizationHelper {

    private static final ResultSetHandler<String> STRING_RESULT_SET = set -> set.getString("value");
    private final DatabaseManager databaseManager;

    public SummarizationHelper(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public List<String> allFacilities() {
        // language=SQLite
        String sql =
                """
                SELECT DISTINCT value FROM huts, json_each(facilities)
                UNION
                SELECT DISTINCT value FROM campsites, json_each(facilities)
                """;
        return databaseManager.querySql(sql, Map.of(), STRING_RESULT_SET);
    }

    public List<String> allVehicles() {
        // language=SQLite
        String sql =
                """
                SELECT DISTINCT value
                FROM campsites, json_each(accessible_vehicles)
                """;
        return databaseManager.querySql(sql, Map.of(), STRING_RESULT_SET);
    }

    public List<String> allActivities() {
        // language=SQLite
        String sql =
                """
                SELECT DISTINCT value FROM campsites, json_each(activities)
                """;
        return this.databaseManager.querySql(sql, Map.of(), STRING_RESULT_SET);
    }
}
