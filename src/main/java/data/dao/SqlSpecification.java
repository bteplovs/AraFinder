package data.dao;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * An interface describing a condition in SQL for filtering something by.
 * The single method takes a table nickname and turns it into a condition for use in ie a WHERE clause.
 *
 * @param <T> The type that this specification is for. This exists primarily for type safety.
 */
@FunctionalInterface
public interface SqlSpecification<T> {
    SqlCondition toSql(String tableNickname);

    default SqlSpecification<T> and(SqlSpecification<T> other) {
        return table -> {
            SqlCondition a = SqlSpecification.this.toSql(table);
            SqlCondition b = other.toSql(table);
            return new SqlCondition(
                    a.text() + " AND " + b.text(),
                    Stream.of(a, b)
                            .map(SqlCondition::paramSet)
                            .flatMap(Collection::stream)
                            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
        };
    }
}
