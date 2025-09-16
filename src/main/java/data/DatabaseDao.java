package data;

import data.repository.CampsiteResultSetHandler;
import data.repository.DatabaseManager;
import data.repository.TripResultSetHandler;
import filter.FilterParameters;
import org.apache.commons.lang3.NotImplementedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.JsonArrayConverter;
import service.JsonObjectConverter;

import java.time.LocalDate;
import java.util.*;


/**
 * A data access object implementation for accessing and modifying data stored via a database.
 */
public class DatabaseDao implements Dao {
    private static final Logger logger = LogManager.getLogger(DatabaseDao.class);

    private final DatabaseManager database;

    public DatabaseDao(DatabaseManager database) {
        this.database = database;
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

        sqlBuilder.append("SELECT * FROM campsites c WHERE TRUE");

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

        return database.querySql(sqlBuilder.toString(), parameters, new CampsiteResultSetHandler());
    }

    @Override
    public void saveCampsites(List<Campsite> campsites) {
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
        JsonArrayConverter converter = new JsonArrayConverter();


        List<Map<String, Object>> batchParameters = campsites.stream()
                .map(campsite -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("objectId", campsite.getObjectId());
                    map.put("name", campsite.getName());
                    map.put("description", campsite.getDescription());
                    map.put("latitude", campsite.getLocation().getLatitude());
                    map.put("longitude", campsite.getLocation().getLongitude());
                    map.put("webpage", campsite.getWebpage());
                    map.put("thumbnail", campsite.getThumbnail().toString());
                    map.put("place", campsite.getPlace());
                    map.put("region", campsite.getRegion());
                    map.put("bookable", campsite.isBookable());
                    map.put("facilities", converter.toJsonString(campsite.getFacilities()));
                    map.put("category", campsite.getCategory());
                    map.put("activities", converter.toJsonString(campsite.getActivities()));
                    map.put("accessibleVehicles", converter.toJsonString(campsite.getAccessibleVehicles()));
                    return map;
                })
                .toList();

        database.runBatchedSql(sql, batchParameters);
    }

    @Override
    public void deleteCampsites(List<Campsite> campsites) {
        // language=SQLite
        String sql = "DELETE FROM campsites WHERE id = :id";

        List<Map<String, Object>> batchParameters = campsites.stream()
                .map(campsite -> Map.<String, Object>of("camp_id", campsite.getObjectId()))
                .toList();

        database.runBatchedSql(sql, batchParameters);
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
    public List<CulturalContent> getCulturalContent(MapPoint point) {
        throw new NotImplementedException();
    }

    @Override
    public List<CulturalContent> getCulturalContent(MapRoute route) {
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

    /**
     * Get all Trips
     * @return a complete list of  all trips from the db. joins with routes table to fully construct the destination object for each trip
     */
    @Override
    public List<Trip> getTrips() {
        String sql = """
                SELECT t.*, r.*, t.name AS trip_name, r.name AS route_name
                FROM trips t
                JOIN routes r ON t.route_id = r.route_id
                """;

        Map<String, Object> parameters = new HashMap<>();

        return database.querySql(sql, parameters, new TripResultSetHandler());
    }

    /**
     * Updates an existing trip in the db - modifying existing trips
     * @param trip The trip to save. Will override another trip with the same id, if it exists
     *
     */
    @Override
    public void saveTrip(Trip trip) {
        String sql = """
                UPDATE trips SET
                    trip_name = :tripName,
                    gear_list = :gearList,
                    notes = :notes,
                    start_date = :startDate,
                    end_date = :endDate
               WHERE trip_id = :tripId 
               """;

        JsonObjectConverter converter = new JsonObjectConverter();
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("tripId", trip.getId());
        parameters.put("tripName", trip.getTripName());
        parameters.put("gearList", converter.toJsonString(trip.getGear()));
        parameters.put("notes", trip.getNotes());
        parameters.put("startDate", trip.getStartDate().toString());
        parameters.put("endDate", trip.getEndDate().toString());

        database.runSql(sql, parameters);
    }

    /**
     * Saves a new trip to the trip table
     * @param tripName the trip name
     * @param startDate the start data
     * @param endDate the end data
     * @param destination the walking route
     * @return the Trip
     */
    @Override
    public Trip saveNewTrip(String tripName, LocalDate startDate, LocalDate endDate, MapPoint destination) {
        int routeId = destination.getObjectId();

        String sql = """
                INSERT INTO trips (trip_name, start_date, end_date, route)
                VALUES (:tripName, :startDate, :endDate, :routeId)
                """;

        Map<String, Object> tripParameters = new HashMap<>();
        tripParameters.put("tripName", tripName);
        tripParameters.put("startDate", startDate);
        tripParameters.put("endDate", endDate);
        tripParameters.put("routeId", routeId);


        int newTripId = database.insertAndGetId(sql, tripParameters);

        return new Trip(
                newTripId,
                tripName,
                startDate,
                endDate,
                "", // default empty notes
                new HashMap<>(), // default empty gear list
                destination
        );
    }

    /**
     * Deletes a trip
     * @param trip The trip to delete.
     */
    @Override
    public void deleteTrip(Trip trip) {
        String sql = "DELETE FROM trips WHERE trip_id = :trip_id";
        Map<String, Object> parameters = Map.of("trip_id", trip.getId());
        database.runSql(sql, parameters);
    }

    /**
     * Util methods to check if a collection is null or empty
     */
    private boolean isNotEmpty(Collection<?> collection) {
        return collection != null && !collection.isEmpty();
    }

    /**
     * Util methods to check if a string is null or empty
     */
    private boolean isNotEmpty(String s) {
        return s != null && !s.isEmpty();
    }
}
