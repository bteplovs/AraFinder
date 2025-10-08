package data.dao;

import data.dao.builder.WalkingRouteBuilder;
import data.filter.SqlSpecification;
import data.model.Difficulty;
import data.model.WalkingRoute;
import data.repository.DatabaseManager;
import data.repository.WalkingRouteResultSetHandler;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.sql2o.ResultSetHandler;

/** A Dao for CRUD operations on walking routes in a database. */
@NotNullByDefault
public class WalkingRouteDao extends MapPointDao<WalkingRoute, WalkingRouteBuilder> {

    public WalkingRouteDao(DatabaseManager database) {
        super(database);
    }

    @Override
    protected String idColumnName() {
        return "route_id";
    }

    @Override
    protected String tableName() {
        return "walking_routes";
    }

    @Override
    protected ResultSetHandler<WalkingRoute> getResultSetHandler() {
        return new WalkingRouteResultSetHandler();
    }

    @Override
    public List<WalkingRoute> get(SqlSpecification<WalkingRoute> filter) {
        SqlCondition condition = filter.toSql("w");
        // language=SQLite
        String sql = "SELECT * FROM walking_routes wr WHERE " + condition.query();
        return database.querySql(sql, condition.params(), getResultSetHandler());
    }

    @Override
    public WalkingRouteBuilder create() {
        return new Builder();
    }

    @Override
    public void createAll(List<WalkingRoute> list) {
        // language=SQLite
        String sql =
                """
                    INSERT OR REPLACE INTO walking_routes (
                        route_id, name, description, latitude, longitude, elevation, route, webpage, thumbnail,
                        region,difficulty, minTime, maxTime, length, routeType
                    ) VALUES (
                        :objectId, :name, :description, :latitude, :longitude, :elevation, :route, :webpage, :thumbnail,
                        :region, :difficulty, :minTime, :maxTime, :length, :routeType
                    )
                """;
        List<Map<String, Object>> batchParameters =
                list.stream()
                        .map(
                                walkingRoute -> {
                                    Map<String, Object> map = new HashMap<>();
                                    map.put("objectId", walkingRoute.getObjectId());
                                    map.put("name", walkingRoute.getName());
                                    map.put("description", walkingRoute.getDescription());
                                    map.put("latitude", walkingRoute.getLocation().getLatitude());
                                    map.put("longitude", walkingRoute.getLocation().getLongitude());
                                    map.put("elevation", walkingRoute.getLocation().getElevation());
                                    map.put("route", walkingRoute.getRoute());
                                    map.put("webpage", walkingRoute.getWebpage());
                                    map.put("thumbnail", walkingRoute.getThumbnail().toString());
                                    map.put("region", walkingRoute.getRegion());
                                    map.put("difficulty", walkingRoute.getDifficulty().name());
                                    map.put("minTime", walkingRoute.getMinTime());
                                    map.put("maxTime", walkingRoute.getMaxTime());
                                    map.put("length", walkingRoute.getLength());
                                    map.put("routeType", walkingRoute.getRouteType().name());
                                    return map;
                                })
                        .toList();

        database.runBatchedSql(sql, batchParameters);
    }

    @Override
    public WalkingRouteBuilder update(WalkingRoute walkingRoute) {
        return new Builder(walkingRoute);
    }

    @SuppressWarnings("unused")
    protected class Builder extends MapPointDao.Builder<WalkingRoute>
            implements WalkingRouteBuilder {

        @Nullable private Difficulty difficulty;
        @Nullable private Integer minTime;
        @Nullable private Integer maxTime;
        @Nullable private WalkingRoute.RouteType routeType;
        @Nullable private String route;
        @Nullable private Integer length;

        /** @param walkingRoute The WalkingRoute with which to prefill this builder with values from. */
        public Builder(WalkingRoute walkingRoute) {
            super(walkingRoute);
            this.difficulty = walkingRoute.getDifficulty();
            this.minTime = walkingRoute.getMinTime();
            this.maxTime = walkingRoute.getMaxTime();
            this.routeType = walkingRoute.getRouteType();
            this.route = walkingRoute.getRoute();
            this.length = walkingRoute.getLength();
        }

        /** Make a builder for a new object with a new unique id */
        public Builder() {
            super();
        }

        @Override
        public Builder difficulty(Difficulty difficulty) {
            this.difficulty = difficulty;
            return this;
        }

        @Override
        public Builder minTime(Integer minTime) {
            this.minTime = minTime;
            return this;
        }

        @Override
        public Builder maxTime(Integer maxTime) {
            this.maxTime = maxTime;
            return this;
        }

        @Override
        public Builder routeType(WalkingRoute.RouteType routeType) {
            this.routeType = routeType;
            return this;
        }

        @Override
        public Builder route(String route) {
            this.route = route;
            return this;
        }

        @Override
        public Builder length(Integer length) {
            this.length = length;
            return this;
        }

        @Override
        public WalkingRoute build() {

            if (length == null)
                throw new IllegalArgumentException("Cannot build walkingroute without length!");
            if (minTime == null)
                throw new IllegalArgumentException("Cannot build walkingroute without minTime!");
            if (maxTime == null)
                throw new IllegalArgumentException("Cannot build walkingroute without maxTime!");
            if (difficulty == null)
                throw new IllegalArgumentException("Cannot build walkingroute without difficulty!");

            Map<String, @Nullable Object> p = getCommonParams();

            p.put("difficulty", difficulty);
            p.put("minTime", minTime);
            p.put("maxTime", maxTime);
            p.put("routeType", routeType);
            p.put("route", route);
            p.put("length", length);

            // language=SQLite
            String sql =
                    """
                    INSERT OR REPLACE INTO walking_routes (
                        route_id, name, description, latitude, longitude, elevation, route, webpage, thumbnail,
                        region,difficulty, minTime, maxTime, length, routeType
                    ) VALUES (
                        :objectId, :name, :description, :latitude, :longitude, :elevation, :route, :webpage, :thumbnail,
                        :region, :difficulty, :minTime, :maxTime, :length, :routeType
                    )
                    """;
            int id = database.insertAndGetId(sql, p);
            return new WalkingRoute(
                    id,
                    name,
                    description,
                    location,
                    webpage,
                    thumbnail,
                    region,
                    route,
                    length,
                    difficulty,
                    minTime,
                    maxTime,
                    routeType);
        }
    }
}
