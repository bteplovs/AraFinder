package data.dao;

import data.dao.builder.CampsiteBuilder;
import data.filter.SqlSpecification;
import data.model.Campsite;
import data.repository.CampsiteResultSetHandler;
import data.repository.DatabaseManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.sql2o.ResultSetHandler;
import service.JsonConverter;

/** A Dao for CRUD operations on {@link Campsite}s in a database. */
@NotNullByDefault
public class CampsiteDao extends MapPointDao<Campsite, CampsiteBuilder> {

    public CampsiteDao(DatabaseManager databaseManager) {
        super(databaseManager);
    }

    @Override
    protected String idColumnName() {
        return "camp_id";
    }

    @Override
    protected String tableName() {
        return "campsites";
    }

    @Override
    protected ResultSetHandler<Campsite> getResultSetHandler() {
        return new CampsiteResultSetHandler();
    }

    @Override
    public List<Campsite> get(SqlSpecification<Campsite> filter) {
        SqlCondition condition = filter.toSql("c");
        String query = "SELECT * FROM campsites c WHERE " + condition.query();

        return database.querySql(query, condition.params(), getResultSetHandler());
    }

    @Override
    public CampsiteBuilder create() {
        return new Builder();
    }

    @Override
    public void createAll(List<Campsite> list) {
        // language=SQLite
        String sql =
                """
                    INSERT OR REPLACE INTO campsites (
                        camp_id, name, description, latitude, longitude, elevation, webpage, thumbnail,
                        place, region, bookable, facilities, category, activities, accessible_vehicles
                    ) VALUES (
                        :objectId, :name, :description, :latitude, :longitude, :elevation, :webpage, :thumbnail,
                        :place, :region, :bookable, :facilities, :category, :activities, :accessibleVehicles
                    )
                """;

        // spotless:off
        List<Map<String, @Nullable Object>> parameters = list.stream().map(campsite -> {
            Map<String, @Nullable Object> map = new HashMap<>();
            map.put("objectId", campsite.getObjectId() == -1 ? null : campsite.getObjectId());
            map.put("name", campsite.getName());
            map.put("description", campsite.getDescription());
            map.put("latitude", campsite.getLocation().getLatitude());
            map.put("longitude", campsite.getLocation().getLongitude());
            map.put("elevation", campsite.getLocation().getElevation());
            map.put("webpage", campsite.getWebpage());
            map.put("thumbnail", campsite.getThumbnail().toString());
            map.put("region", campsite.getRegion());
            map.put("bookable", campsite.isBookable());
            map.put("facilities", JsonConverter.setToJsonString(campsite.getFacilities()));
            map.put("category", campsite.getCategory());
            map.put("activities", JsonConverter.setToJsonString(campsite.getActivities()));
            map.put("accessibleVehicles", JsonConverter.setToJsonString(campsite.getAccessibleVehicles()));
            return map;
        }).toList();
        // spotless:on
        database.runBatchedSql(sql, parameters);
    }

    @Override
    public CampsiteBuilder update(Campsite campsite) {
        return new Builder(campsite);
    }

    /**
     * An inner class that can build campsites then save the finished built object.
     * Without being an inner class it could not access the {@link DatabaseManager} held by {@link MapPointDao}
     */
    @SuppressWarnings("unused")
    private class Builder extends MapPointDao.Builder<Campsite> implements CampsiteBuilder {

        @Nullable private Boolean bookable;
        @Nullable private Set<String> facilities;
        @Nullable private String category;
        @Nullable private Set<String> activities;
        @Nullable private Set<String> accessibleVehicles;

        /** @param campsite The Campsite with which to prefill this builder with values from. */
        protected Builder(Campsite campsite) {
            super(campsite);
            this.bookable = campsite.isBookable();
            this.facilities = campsite.getFacilities();
            this.category = campsite.getCategory();
            this.activities = campsite.getActivities();
            this.accessibleVehicles = campsite.getAccessibleVehicles();
        }

        /** Make a builder for a new object with a new unique id */
        protected Builder() {
            super();
        }

        @Override
        public Builder withBookable(@Nullable Boolean bookable) {
            this.bookable = bookable;
            return this;
        }

        @Override
        public Builder withFacilities(@Nullable Set<String> facilities) {
            this.facilities = facilities;
            return this;
        }

        @Override
        public Builder withCategory(@Nullable String category) {
            this.category = category;
            return this;
        }

        @Override
        public Builder withActivities(@Nullable Set<String> activities) {
            this.activities = activities;
            return this;
        }

        @Override
        public Builder withAccessibleVehicles(@Nullable Set<String> accessibleVehicles) {
            this.accessibleVehicles = accessibleVehicles;
            return this;
        }

        @Override
        public Campsite build() {
            // language=SQLite
            String sql =
                    """
                    INSERT OR REPLACE INTO campsites (
                        camp_id, name, description, latitude, longitude, elevation, webpage, thumbnail,
                        place, region, bookable, facilities, category, activities, accessible_vehicles
                    ) VALUES (
                        :objectId, :name, :description, :latitude, :longitude, :elevation, :webpage, :thumbnail,
                        :place, :region, :bookable, :facilities, :category, :activities, :accessibleVehicles
                    )
                """;

            if (bookable == null)
                throw new IllegalStateException("Cannot build campsite without bookable!");

            Map<String, @Nullable Object> parameters = super.getCommonParams();
            parameters.put("bookable", bookable);
            parameters.put("facilities", JsonConverter.setToJsonString(facilities));
            parameters.put("category", category);
            parameters.put("activities", JsonConverter.setToJsonString(activities));
            parameters.put("accessibleVehicles", JsonConverter.setToJsonString(accessibleVehicles));

            int id = database.insertAndGetId(sql, parameters);
            return new Campsite(
                    id,
                    name,
                    description,
                    location,
                    webpage,
                    thumbnail,
                    region,
                    bookable,
                    facilities == null ? Set.of() : facilities,
                    category,
                    activities == null ? Set.of() : activities,
                    accessibleVehicles == null ? Set.of() : accessibleVehicles);
        }
    }
}
