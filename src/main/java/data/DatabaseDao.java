package data;

import data.repository.CampsiteResultSetHandler;
import data.repository.DatabaseManager;
import filter.FilterParameters;
import org.apache.commons.lang3.NotImplementedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.sql2o.Connection;
import org.sql2o.Query;
import service.JsonArrayConverter;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * A data access object implementation for accessing and modifying data stored via a database.
 */
public class DatabaseDao implements Dao {
    private static final Logger logger = LogManager.getLogger(DatabaseDao.class);

    private final DatabaseManager database;

    public DatabaseDao(DatabaseManager database) {
        this.database = database;


        try {
            //create table is empty
            database.runSqlFromFile("initialise_database.sql");

        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }


    @Override
    public List<Hut> getHuts(FilterParameters filterParameters) {
        throw new NotImplementedException();
    }

    @Override
    public void saveHuts(List<Hut> huts) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteHuts(List<Hut> huts) {
        throw new NotImplementedException();
    }

    @Override
    public List<Campsite> getCampsites(FilterParameters filterParameters) {
        StringBuilder sqlBuilder = new StringBuilder();
        Map<String, Object> parameters = new HashMap<>();

        sqlBuilder.append("SELECT * FROM campsites c WHERE 1=1 ");

        // Only add conditions if the corresponding filter values are non-null and not empty
        if (isNotEmpty(filterParameters.getTextQuery())) {
            sqlBuilder.append(" AND name LIKE :name_like");
            parameters.put("name_like", "%" + filterParameters.getTextQuery() + "%");
        }

        if (isNotEmpty(filterParameters.getRegionsAnyOf())) {
            sqlBuilder.append(" AND region IN (:regions)");
            parameters.put("regions", filterParameters.getRegionsAnyOf());
        }

        if (isNotEmpty(filterParameters.getActivitiesAnyOf())) {
            sqlBuilder.append(" AND EXISTS (SELECT 1 FROM json_each(c.activities) a WHERE a.value IN (:activities))");
            parameters.put("activities", filterParameters.getActivitiesAnyOf());
        }

        if (isNotEmpty(filterParameters.getAccessByAnyOf())) {
            sqlBuilder.append(" AND EXISTS (SELECT 1 FROM json_each(c.accessible_vehicles) v WHERE v.value IN (:accessibleVehicles))");
            parameters.put("accessibleVehicles", filterParameters.getAccessByAnyOf());
        }

        return  database.querySql(sqlBuilder.toString(), parameters, new CampsiteResultSetHandler());
    }

    @Override
    public void saveCampsites(List<Campsite> campsites) {
        String sql = """
                    INSERT OR REPLACE INTO campsites (
                        camp_id, name, description, latitude, longitude, webpage, thumbnail,
                        place, region, bookable, facilities, category, activities, accessible_vehicles
                    ) VALUES (
                        :objectId, :name, :description, :latitude, :longitude, :webpage, :thumbnail,
                        :place, :region, :bookable, :facilities, :category, :activities, :accessibleVehicles
                    )
                """;
        JsonArrayConverter converter = new JsonArrayConverter();


        try (Connection con = database.getSql2o().beginTransaction()) {
            Query query = con.createQuery(sql);

            for (Campsite campsite : campsites) {
                query
                        .addParameter("objectId", campsite.getObjectId())
                        .addParameter("name", campsite.getName())
                        .addParameter("description", campsite.getDescription())
                        .addParameter("latitude", campsite.getLocation().getLatitude())
                        .addParameter("longitude", campsite.getLocation().getLongitude())
                        .addParameter("webpage", campsite.getWebpage())
                        .addParameter("thumbnail", campsite.getThumbnail().toString())
                        .addParameter("place", campsite.getPlace())
                        .addParameter("region", campsite.getRegion())
                        .addParameter("bookable", campsite.isBookable())
                        .addParameter("facilities", converter.toJsonString(campsite.getFacilities()))
                        .addParameter("category", campsite.getCategory())
                        .addParameter("activities", converter.toJsonString(campsite.getActivities()))
                        .addParameter("accessibleVehicles", converter.toJsonString(campsite.getAccessibleVehicles()))
                        .addToBatch(); // Add this set of parameters to the batch
            }

            query.executeBatch();  // Executes all batched inserts
            con.commit();          // Commit the transaction
        }
    }

    @Override
    public void deleteCampsites(List<Campsite> campsites) {
        String sql = "DELETE FROM campsites WHERE id = :id";

        try (Connection conn = database.getSql2o().beginTransaction()) {
            Query query = conn.createQuery(sql);

            for (Campsite campsite : campsites) {
                query.addParameter("camp_id", campsite.getObjectId())
                        .addToBatch();
            }

            query.executeBatch();  // Executes all batched insert
            conn.commit();
        }
    }

    @Override
    public List<WalkingRoute> getWalkingRoutes(FilterParameters filterParameters) {
        throw new NotImplementedException();
    }

    @Override
    public void saveWalkingRoutes(List<WalkingRoute> walkingRoutes) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteWalkingRoutes(List<WalkingRoute> walkingRoutes) {
        throw new NotImplementedException();
    }

    @Override
    public CulturalContent getCulturalContent(MapPoint point) {
        throw new NotImplementedException();
    }

    @Override
    public CulturalContent getCulturalContent(MapRoute route) {
        throw new NotImplementedException();
    }

    @Override
    public List<CulturalContent> getAllCulturalContent() {
        throw new NotImplementedException();
    }

    @Override
    public void saveCulturalContent(MapPoint point, CulturalContent culturalContent) {
        throw new NotImplementedException();
    }

    @Override
    public void saveCulturalContent(MapRoute route, CulturalContent culturalContent) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteCulturalContent(MapPoint point) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteCulturalContent(MapRoute route) {
        throw new NotImplementedException();
    }

    @Override
    public List<Trip> getTrips() {
        throw new NotImplementedException();
    }

    @Override
    public void saveTrip(Trip trip) {
        throw new NotImplementedException();
    }

    @Override
    public Trip saveNewTrip(String tripName, LocalDate startDate, LocalDate endDate, MapPoint destination) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteTrip(Trip trip) {
        throw new NotImplementedException();
    }

    private boolean isNotEmpty(Collection<?> collection) {
        return collection != null && !collection.isEmpty();
    }

    private boolean isNotEmpty(String s) {
        return s != null && !s.isEmpty();
    }
}
