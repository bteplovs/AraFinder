package data.dao;

import java.util.Map;
import java.util.Set;

/**
 * An SQL Condition an SQL Condition string (such as TRUE or id = :id) and the parameters for filling that condition.
 * @param query     The condition, such as {@code TRUE}, {@code id = :id} or {@code name LIKE :name AND bookable = :book}
 * @param params    A map of named parameters for the query condition.
 */
public record SqlCondition(String query, Map<String, Object> params) {
    public static final SqlCondition TRUE = new SqlCondition("TRUE", Map.of());

    public Set<Map.Entry<String, Object>> paramSet() {
        return params.entrySet();
    }
}
