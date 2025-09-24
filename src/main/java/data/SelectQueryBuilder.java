package data;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class SelectQueryBuilder {
    private final StringBuilder sql;
    private final Map<String, Object> parameters = new HashMap<>();

    public SelectQueryBuilder(String query) {
        sql = new StringBuilder(query);
    }

    public SelectQueryBuilder andStringLike(String field, String value) {
        String param = field + "_like";
        sql.append(" AND LOWER(").append(field).append(") LIKE :").append(param);
        parameters.put(param, '%' + value + '%');
        return this;
    }

    public SelectQueryBuilder andStringIn(String field, String value) {
        String param = field + "_in";
        sql.append(" AND LOWER(").append(field).append(") IN :").append(param);
        parameters.put(param, value);
        return this;
    }

    /**
     * Appends a condition to this Sql that checks if any value from the values is present in the json array representation of the value at {@code field} in {@code table}.
     * For conditions like: {@code "EXISTS (SELECT 1 FROM json_each(c.facilities) v WHERE LOWER(v.value) IN (:facilities))"}
     *
     */
    public SelectQueryBuilder andAnyOf(String table, String field, Collection<String> values) {
        String param = field + "_anyOf";
        sql.append(" AND EXISTS (SELECT 1 FROM json_each(")
                .append(table)
                .append('.')
                .append(field)
                .append(") v WHERE LOWER(v.value) IN (:")
                .append(param)
                .append(")");
        return this;
    }

    /**
     * Appends a generic and condition to the query
     * @param condition
     * @param parameter
     * @param value
     * @return
     */
    public SelectQueryBuilder andWithParameter(String condition, String parameter, Object value) {
        sql.append(" AND ").append(condition);
        parameters.put(parameter, value);
        return this;
    }
}
