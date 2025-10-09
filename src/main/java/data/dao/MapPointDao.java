package data.dao;

import data.dao.builder.MapPointBuilder;
import data.model.MapPoint;
import data.model.Point;
import data.repository.DatabaseManager;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.sql2o.ResultSetHandler;

/**
 * A Dao for MapPoint objects that has helpers and concrete implementations for some of the commonalities between all MapPoints.
 * @see SqlDao
 */
@NotNullByDefault
public abstract class MapPointDao<T extends MapPoint, B extends MapPointBuilder<T>>
        implements SqlDao<T, B> {

    protected final DatabaseManager database;

    public MapPointDao(DatabaseManager database) {
        this.database = database;
    }

    @Override
    public final List<T> getAll() {
        // language=SQLite
        return database.querySql("SELECT * FROM " + tableName(), Map.of(), getResultSetHandler());
    }

    @Override
    public final @Nullable T getById(int id) {
        return database
                .querySql(
                        // language=SQLite
                        "SELECT * FROM " + tableName() + " WHERE " + idColumnName() + " = :id",
                        Map.of("id", id),
                        getResultSetHandler())
                .stream()
                .findFirst()
                .orElse(null);
    }

    protected abstract String idColumnName();

    protected abstract String tableName();

    protected abstract ResultSetHandler<T> getResultSetHandler();

    @Override
    public final void delete(List<T> points) {
        // language=SQLite
        String sql = "DELETE FROM " + tableName() + " WHERE " + idColumnName() + " = :id";

        List<Map<String, Object>> batchParameters =
                points.stream()
                        .map(mapPoint -> Map.<String, Object>of("id", mapPoint.getObjectId()))
                        .toList();

        database.runBatchedSql(sql, batchParameters);
    }

    @SuppressWarnings("unused")
    protected abstract static class Builder<T extends MapPoint> extends BaseBuilder<T>
            implements MapPointBuilder<T> {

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

        @Override
        public MapPointBuilder<T> withName(String name) {
            this.name = name;
            return this;
        }

        @Override
        public Builder<T> withDescription(String description) {
            this.description = description;
            return this;
        }

        @Override
        public Builder<T> withLocation(Point location) {
            this.location = location;
            return this;
        }

        @Override
        public Builder<T> withWebpage(String webpage) {
            this.webpage = webpage;
            return this;
        }

        @Override
        public Builder<T> withThumbnail(URL thumbnail) {
            this.thumbnail = thumbnail;
            return this;
        }

        @Override
        public Builder<T> withRegion(String region) {
            this.region = region;
            return this;
        }

        /**
         * @return SQL parameters common to all MapPoint objects
         */
        protected Map<String, @Nullable Object> getCommonParams() {
            if (location == null)
                throw new IllegalStateException("Cannot build MapPoint without location");
            if (region == null)
                throw new IllegalStateException("Cannot build MapPoint without region");

            Map<String, @Nullable Object> params = new HashMap<>();

            params.put("objectId", id);
            params.put("name", name);
            params.put("description", description);
            params.put("latitude", location.getLatitude());
            params.put("longitude", location.getLongitude());
            params.put("elevation", location.getElevation());
            params.put("webpage", webpage);
            params.put("thumbnail", thumbnail == null ? null : thumbnail.toString());
            params.put("region", region);

            return params;
        }
    }
}
