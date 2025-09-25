package data.filter;

import static org.junit.jupiter.api.Assertions.*;

import data.dao.SqlCondition;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SqlSpecificationTest {

    @Test
    void andTrivial() {
        var a = Specifications.alwaysTrue();
        var b = Specifications.alwaysTrue();
        var expected = new SqlCondition("TRUE AND TRUE", Map.of());
        assertEquals(expected, a.and(b).toSql("n/a"));
    }

    @Test
    void andNested() {
        var a = Specifications.alwaysTrue();
        var b = Specifications.alwaysTrue();
        var c = Specifications.alwaysTrue();
        var d = Specifications.alwaysTrue();
        var expected = new SqlCondition("TRUE AND TRUE AND TRUE AND TRUE", Map.of());
        assertEquals(expected, a.and(b).and(c).and(d).toSql("n/a"));
    }

    @Test
    <T> void andActual() {
        SqlSpecification<T> a =
                _t -> new SqlCondition("variants IN (:variants)", Map.of("variants", "a,b,c"));
        SqlSpecification<T> b =
                _t -> new SqlCondition("variants IN (:variants2)", Map.of("variants2", "d,e,f"));
        var expected =
                new SqlCondition(
                        "variants IN (:variants) AND variants IN (:variants2)",
                        Map.of("variants", "a,b,c", "variants2", "d,e,f"));
        assertEquals(expected, a.and(b).toSql("n/a"));
    }
}
