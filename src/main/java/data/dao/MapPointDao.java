package data.dao;

import data.model.MapPoint;
import data.model.Point;
import data.repository.DatabaseManager;
import java.net.URL;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.sql2o.ResultSetHandler;

/**
 * A Dao for MapPoint objects that has helpers for some of the commonalities between all MapPoints.
 * @see Dao
 */
@NotNullByDefault
public abstract class MapPointDao<
                T extends MapPoint, F extends FilterParameters<T>, C extends Dao.Builder<T>>
        implements Dao<T, F, C> {

    protected final DatabaseManager database;

    protected MapPointDao(DatabaseManager database) {
        this.database = database;
    }

    @Override
    public final List<T> getAll() {
        // language=SQLite
        return database.querySql("SELECT * FROM " + tableName(), Map.of(), getResultSetHandler());
    }

    @Override
    public final @Nullable T getById(int id) {
        // language=SQLite
        return database.querySql("SELECT * FROM " + tableName() + " WHERE id :id", Map.of("id", id), getResultSetHandler())
                .stream().findFirst().orElse(null);
    }

    protected abstract String tableName();

    protected abstract ResultSetHandler<T> getResultSetHandler();

    @Override
    public final void delete(List<T> points) {
        // language=SQLite
        String sql = "DELETE FROM " + tableName() + " WHERE id = :id";

        List<Map<String, Object>> batchParameters = points.stream()
                .map(mapPoint -> Map.<String, Object>of("id", mapPoint.getObjectId()))
                .toList();

        database.runBatchedSql(sql, batchParameters);
    }

    protected abstract static class Builder<T> extends Dao.Builder<T> {

        @Nullable protected String name;
        @Nullable protected String description;
        @Nullable protected Point location;
        @Nullable protected String webpage;
        @Nullable protected URL thumbnail;
        @Nullable protected String region;

        /** @param mapPoint The MapPoint with which to prefill this builder with values from. */
        protected Builder(MapPoint mapPoint) {
            super(mapPoint.getObjectId());
            this.name = mapPoint.getName();
            this.description = mapPoint.getDescription();
            this.location = mapPoint.getLocation();
            this.webpage = mapPoint.getWebpage();
            this.thumbnail = mapPoint.getThumbnail();
            this.region = mapPoint.getRegion();
        }

        /** Make a builder for a new object with a new unique id */
        protected Builder() {
            super();
        }

        Builder<T> withName(String name) {
            this.name = name;
            return this;
        }

        Builder<T> withDescription(String description) {
            this.description = description;
            return this;
        }

        Builder<T> withLocation(Point location) {
            this.location = location;
            return this;
        }

        Builder<T> withWebpage(String webpage) {
            this.webpage = webpage;
            return this;
        }

        Builder<T> withThumbnail(URL thumbnail) {
            this.thumbnail = thumbnail;
            return this;
        }

        Builder<T> withRegion(String region) {
            this.region = region;
            return this;
        }
    }

    /**
     * Util methods to check if a collection is null or empty
     */
    protected static boolean isNotEmpty(@Nullable Collection<?> collection) {
        return collection != null && !collection.isEmpty();
    }

    /**
     * Util methods to check if a string is null or empty
     */
    protected static boolean isNotEmpty(@Nullable String s) {
        return s != null && !s.isEmpty();
    }

    /**
     * Util methods to check if a Double is null, NaN or Infinite
     */
    protected static boolean isNotEmpty(@Nullable Double s) {
        return s != null && !s.isInfinite() && !s.isNaN();
    }
}
