package data.dao;

import java.util.Map;
import java.util.Set;

public record SqlCondition(String query, Map<String, Object> params) {
    public static final SqlCondition TRUE = new SqlCondition("TRUE", Map.of());

    public Set<Map.Entry<String, Object>> paramSet() {
        return params.entrySet();
    }
}
