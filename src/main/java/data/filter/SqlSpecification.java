package data.filter;

import data.dao.SqlCondition;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * An interface describing a condition in SQL for filtering something by.
 * The single method takes a table nickname and turns it into a condition for use in ie a WHERE clause, using the
 * nickname to refer to properties of the table if need-be.
 * Implementations are encouraged to be lambdas to avoid the boilerplate of classes.
 *
 * @param <T> The type that this specification is for. This exists for type safety so that conditions can specify what types they can operate on.
 */
@FunctionalInterface
public interface SqlSpecification<T> {

    static <T> SqlSpecification<T> empty() {
        return t -> SqlCondition.TRUE;
    }

    /** Convert this specification to an SQL query condition */
    SqlCondition toSql(String tableNickname);

    /** Combine this specification with another one using an AND condition */
    default SqlSpecification<T> and(SqlSpecification<T> other) {
        return table -> {
            SqlCondition a = SqlSpecification.this.toSql(table);
            SqlCondition b = other.toSql(table);
            return new SqlCondition(
                    a.query() + " AND " + b.query(),
                    Stream.of(a, b)
                            .map(SqlCondition::paramSet)
                            .flatMap(Collection::stream)
                            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
        };
    }
}
