package data;

import data.repository.CampsiteResultSetHandler;
import data.repository.DatabaseManager;
import filter.FilterParameters;
import filter.FilterParametersBuilder;
import org.apache.commons.lang3.NotImplementedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.sql2o.Connection;
import org.sql2o.Query;
import service.JsonArrayConverter;

import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;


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

            //add data if there is none
            // NOTE: this is temporary.

            List<Campsite> campsites = new ArrayList<>();


            for (int i = 0; i < 10000; i++) {
                campsites.add(new Campsite(
                        i,                                              // objectId
                        String.format("Test Campsite %d", i + 1),      // name
                        String.format("Description for campsite %d located in a scenic area", i + 1), // description
                        new Point(-43.5321 + (i * 0.01), 172.6362 + (i * 0.01)), // location (Canterbury coords)
                        String.format("https://example.com/campsite%d", i + 1),    // webpage
                        new URL("https://example.com/images/placeholder.jpg"),                                           // thumbnail URL
                        String.format("Location %d", i + 1),           // place
                        i % 2 == 0 ? "canterbury" : "otago",          // region (alternate)
                        i % 3 != 0,                                    // bookable (most are bookable)
                        Set.of("toilets", "water", i % 2 == 0 ? "fire_pit" : "picnic_table"), // facilities
                        i % 4 == 0 ? "premium" : "standard",          // category
                        Set.of("hiking", i % 2 == 0 ? "fishing" : "swimming"), // activities
                        Set.of("foot", i % 2 == 0 ? "2wd accessible" : "4wd only")    // accessibleVehicles
                ));
            }

            if (database.isEmpty("campsites")) {
                // logic to add data
                saveCampsites(campsites);
            }

            List<Campsite> campsites1 = getCampsites(new FilterParametersBuilder()
                    .textQuery("1")
                    .facilitiesAnyOf("water", "toilets")
                    .regionsAnyOf("Canterbury")
                    .activitiesAnyOf("fishing")
                    .accessByAnyOf("2WD accessible")
                    .build());

            logger.info("Campsites: " + campsites1);
            logger.info("Campsites size: " + campsites1.size());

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
        sqlBuilder.append("SELECT * FROM campsites c WHERE 1=1 ");

        // Only add conditions if the corresponding filter values are non-null and not empty
        if (filterParameters.getTextQuery() != null && !filterParameters.getTextQuery().isEmpty()) {
            sqlBuilder.append(" AND name LIKE :name_like");
        }

        if (filterParameters.getRegionsAnyOf() != null && !filterParameters.getRegionsAnyOf().isEmpty()) {
            sqlBuilder.append(" AND region IN (:regions)");
        }

        if (filterParameters.getFacilitiesAnyOf() != null && !filterParameters.getFacilitiesAnyOf().isEmpty()) {
            sqlBuilder.append(" AND EXISTS (SELECT 1 FROM json_each(c.facilities) f WHERE f.value IN (:facilities))");
        }

        if (filterParameters.getActivitiesAnyOf() != null && !filterParameters.getActivitiesAnyOf().isEmpty()) {
            sqlBuilder.append(" AND EXISTS (SELECT 1 FROM json_each(c.activities) a WHERE a.value IN (:activities))");
        }

        if (filterParameters.getAccessByAnyOf() != null && !filterParameters.getAccessByAnyOf().isEmpty()) {
            sqlBuilder.append(" AND EXISTS (SELECT 1 FROM json_each(c.accessible_vehicles) v WHERE v.value IN (:accessibleVehicles))");
        }
        String sql = sqlBuilder.toString();

        logger.info("SQL: " + sql);

        List<Campsite> campsites = new ArrayList<>();

        try (Connection conn = database.getSql2o().open()) {
            Query query = conn.createQuery(sql);

            if (filterParameters.getTextQuery() != null && !filterParameters.getTextQuery().isEmpty()) {
                query.addParameter("name_like", "%" + filterParameters.getTextQuery() + "%");
            }

            if (filterParameters.getRegionsAnyOf() != null && !filterParameters.getRegionsAnyOf().isEmpty()) {
                query.addParameter("regions", filterParameters.getRegionsAnyOf());
            }

            if (filterParameters.getFacilitiesAnyOf() != null && !filterParameters.getFacilitiesAnyOf().isEmpty()) {
                query.addParameter("facilities", filterParameters.getFacilitiesAnyOf());
            }

            if (filterParameters.getActivitiesAnyOf() != null && !filterParameters.getActivitiesAnyOf().isEmpty()) {
                query.addParameter("activities", filterParameters.getActivitiesAnyOf());
            }

            if (filterParameters.getAccessByAnyOf() != null && !filterParameters.getAccessByAnyOf().isEmpty()) {
                query.addParameter("accessibleVehicles", filterParameters.getAccessByAnyOf());
            }
            campsites = query.executeAndFetch(new CampsiteResultSetHandler());
        }

        return campsites;
    }

    @Override
    public void saveCampsites(List<Campsite> campsites) {
        String sql = """
                    INSERT INTO campsites (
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
                        .addParameter("facilities", converter.toDatabaseParam(campsite.getFacilities()))
                        .addParameter("category", campsite.getCategory())
                        .addParameter("activities", converter.toDatabaseParam(campsite.getActivities()))
                        .addParameter("accessibleVehicles", converter.toDatabaseParam(campsite.getAccessibleVehicles()))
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
}
