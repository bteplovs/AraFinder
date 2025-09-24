package data.dao;

import data.SelectQueryBuilder;
import data.model.Campsite;
import data.repository.CampsiteResultSetHandler;
import data.repository.DatabaseManager;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.sql2o.ResultSetHandler;
import service.JsonConverter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@NotNullByDefault
public class CampsiteDao extends MapPointDao<Campsite, CampsiteFilter, CampsiteDao.Builder> {

    public CampsiteDao(DatabaseManager databaseManager) {
        super(databaseManager);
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
    public List<Campsite> get(CampsiteFilter filter) {
        SelectQueryBuilder selectQueryBuilder = new SelectQueryBuilder("SELECT * FROM campsites c WHERE TRUE");
        Map<String, Object> parameters = new HashMap<>();

        // Only add conditions if the corresponding filter values are non-null and not empty
        if (isNotEmpty(filter.getTextQuery()))
            selectQueryBuilder.andWithParameter("LOWER(name) LIKE :name_like", "name_like", "%" + filter.getTextQuery() + "%");
        if (isNotEmpty(filter.getRegionsAnyOf()))
            selectQueryBuilder.andWithParameter("LOWER(region) IN (:regions)", "regions", filter.getRegionsAnyOf());
        if (isNotEmpty(filter.getActivitiesAnyOf()))
            selectQueryBuilder.andWithParameter("EXISTS (SELECT 1 FROM json_each(c.activities) a WHERE LOWER(a.value) IN (:activities))", "activities", filter.getActivitiesAnyOf());
        if (isNotEmpty(filter.getFacilitiesAnyOf()))
            selectQueryBuilder.andAnyOf("EXISTS (SELECT 1 FROM json_each(c.facilities) v WHERE LOWER(v.value) IN (:facilities))", "facilities", filter.getFacilitiesAnyOf());
        if (isNotEmpty(filter.getAccessByAnyOf()))
            selectQueryBuilder.andAnyOf("c", "accessible_vehicles", filter.getAccessByAnyOf());

        return database.querySql(selectQueryBuilder.toString(), parameters, getResultSetHandler());
    }

    @Override
    public Builder create() {
        return new Builder();
    }

    @Override
    public void createAll(List<Campsite> list) {
        // language=SQLite
        String sql = """ 
                    INSERT OR REPLACE INTO campsites (
                        camp_id, name, description, latitude, longitude, webpage, thumbnail,
                        place, region, bookable, facilities, category, activities, accessible_vehicles
                    ) VALUES (
                        :objectId, :name, :description, :latitude, :longitude, :webpage, :thumbnail,
                        :place, :region, :bookable, :facilities, :category, :activities, :accessibleVehicles
                    )
                """;

        List<Map<String, @Nullable Object>> parameters = list.stream().map(campsite -> {
            Map<String, @Nullable Object> map = new HashMap<>();
            map.put("objectId", campsite.getObjectId() == -1 ? null : campsite.getObjectId());
            map.put("name", campsite.getName());
            map.put("description", campsite.getDescription());
            map.put("latitude", campsite.getLocation().getLatitude());
            map.put("longitude", campsite.getLocation().getLongitude());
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
        database.runBatchedSql(sql, parameters);
    }

    @Override
    public Builder update(Campsite campsite) {
        return new Builder(campsite);
    }

    public class Builder extends MapPointDao.Builder<Campsite> {
        
        @Nullable private Boolean bookable;
        @Nullable private Set<String> facilities;
        @Nullable private String category;
        @Nullable private Set<String> activities;
        @Nullable private Set<String> accessibleVehicles;
        
        protected Builder(Campsite campsite) {
            super(campsite);
            this.bookable = campsite.isBookable();
            this.facilities = campsite.getFacilities();
            this.category = campsite.getCategory();
            this.activities = campsite.getActivities();
            this.accessibleVehicles = campsite.getAccessibleVehicles();
        }

        protected Builder() { super();}

        public Builder withBookable(@Nullable Boolean bookable) {
            this.bookable = bookable;
            return this;
        }

        public Builder withFacilities(@Nullable Set<String> facilities) {
            this.facilities = facilities;
            return this;
        }

        public Builder withCategory(@Nullable String category) {
            this.category = category;
            return this;
        }

        public Builder withActivities(@Nullable Set<String> activities) {
            this.activities = activities;
            return this;
        }

        public Builder withAccessibleVehicles(@Nullable Set<String> accessibleVehicles) {
            this.accessibleVehicles = accessibleVehicles;
            return this;
        }

        @Override
        public Campsite build() {
            // language=SQLite
            String sql = """ 
                    INSERT OR REPLACE INTO campsites (
                        camp_id, name, description, latitude, longitude, webpage, thumbnail,
                        place, region, bookable, facilities, category, activities, accessible_vehicles
                    ) VALUES (
                        :objectId, :name, :description, :latitude, :longitude, :webpage, :thumbnail,
                        :place, :region, :bookable, :facilities, :category, :activities, :accessibleVehicles
                    )
                """;

            if (location == null)
                throw new IllegalStateException("Cannot build campsite without location!");
            if (bookable == null)
                throw new IllegalStateException("Cannot build campsite without bookable!");

            Map<String, @Nullable Object> parameters = new HashMap<>();
            parameters.put("objectId", id);
            parameters.put("name", name);
            parameters.put("description", description);
            parameters.put("latitude", location.getLatitude());
            parameters.put("longitude", location.getLongitude());
            parameters.put("webpage", webpage);
            parameters.put("thumbnail", thumbnail == null ? null : thumbnail.toString());
            parameters.put("region", region);
            parameters.put("bookable", bookable);
            parameters.put("facilities", JsonConverter.setToJsonString(facilities));
            parameters.put("category", category);
            parameters.put("activities", JsonConverter.setToJsonString(activities));
            parameters.put("accessibleVehicles", JsonConverter.setToJsonString(accessibleVehicles));

            int id = database.insertAndGetId(sql, parameters);
            return new Campsite(id, name, description, location, webpage, thumbnail, region, bookable, facilities, category, activities, accessibleVehicles);
        }
    }
}
