package data;

import data.dao.CampsiteDao;
import data.dao.CampsiteFilter;
import data.model.Campsite;
import data.model.CulturalContent;
import data.model.Hut;
import data.model.MapPoint;
import data.model.Trip;
import data.model.WalkingRoute;
import data.repository.*;
import filter.FilterParameters;
import service.xlsximporter.XlsxImporter;
import service.xlsximporter.parsers.WalkingRouteRowParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import service.JsonConverter;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * A data access object implementation for accessing and modifying data stored via a database.
 */
@Deprecated // spotless:off
@NotNullByDefault
public class DatabaseDao implements Dao {
    private static final Logger logger = LogManager.getLogger(DatabaseDao.class);

    private final DatabaseManager database;

    private final data.dao.Dao<Campsite, data.dao.FilterParameters<Campsite>, data.dao.Dao.Builder<Campsite>> campsites;

    public DatabaseDao(DatabaseManager database, boolean fillTable) {
        this.database = database;
        this.campsites = new CampsiteDao(database);

        if (fillTable && database.isTableEmpty("walking_routes")) {
            XlsxImporter<WalkingRoute> xlsxImporter = new XlsxImporter<>(new WalkingRouteRowParser());
            List<WalkingRoute> walkingRoutes =  xlsxImporter.importFromStream(getClass().getResourceAsStream("/data/walking_routes.xlsx"));

            logger.info("Loaded {} routes",walkingRoutes.size());
            saveWalkingRoutes(walkingRoutes);
        }
    }


    @Override
    public List<Hut> getHuts(@Nullable FilterParameters filterParameters) {
        StringBuilder sqlBuilder = new StringBuilder();
        Map<String, Object> parameters = new HashMap<>();

        sqlBuilder.append("SELECT * FROM huts h WHERE TRUE");

        if (filterParameters != null) {
            // Only add conditions if the corresponding filter values are non-null and not empty
            if (isNotEmpty(filterParameters.getTextQuery())) {
                sqlBuilder.append(" AND LOWER(name) LIKE :name_like");
                parameters.put("name_like", "%" + filterParameters.getTextQuery() + "%");
            }
            if (isNotEmpty(filterParameters.getRegionsAnyOf())) {
                sqlBuilder.append(" AND LOWER(region) IN (:regions)");
                parameters.put("regions", filterParameters.getRegionsAnyOf());
            }
            if (isNotEmpty(filterParameters.getFacilitiesAnyOf())) {
                sqlBuilder.append(" AND EXISTS (SELECT 1 FROM json_each(h.facilities) v WHERE LOWER(v.value) IN (:facilities))");
                parameters.put("facilities", filterParameters.getFacilitiesAnyOf());
            }
        }

        return database.querySql(sqlBuilder.toString(), parameters, new HutResultSetHandler());
    }


    @Override
    public void saveHuts(List<Hut> huts) {
        // language=SQLite
        String sql = """ 
                    INSERT OR REPLACE INTO huts (
                        hut_id, name, description, latitude, longitude, webpage, thumbnail,
                        place, region, bookable, facilities
                    ) VALUES (
                        :objectId, :name, :description, :latitude, :longitude, :webpage, :thumbnail,
                        :place, :region, :bookable, :facilities
                    )
                """;


        List<Map<String, Object>> batchParameters = huts.stream()
                .map(hut -> {
                    Map<String, @Nullable Object> map = new HashMap<>();
                    map.put("objectId", hut.getObjectId() == -1 ? null : hut.getObjectId());
                    map.put("name", hut.getName());
                    map.put("description", hut.getDescription());
                    map.put("latitude", hut.getLocation().getLatitude());
                    map.put("longitude", hut.getLocation().getLongitude());
                    map.put("webpage", hut.getWebpage());
                    map.put("thumbnail", hut.getThumbnail().toString());
                    map.put("region", hut.getRegion());
                    map.put("bookable",hut.isBookable());
                    map.put("facilities", JsonConverter.setToJsonString(hut.getFacilities()));
                    return map;
                })
                .toList();

        database.runBatchedSql(sql, batchParameters);
    }

    @Override
    public void deleteHuts(List<Hut> huts) {
        // language=SQLite
        String sql = "DELETE FROM huts WHERE hut_id = :hut_id";

        List<Map<String, Object>> batchParameters = huts.stream()
                .map(hut -> Map.<String, Object>of("hut_id", hut.getObjectId()))
                .toList();

        database.runBatchedSql(sql, batchParameters);


    }

    @Override
    public List<Campsite> getCampsites(@Nullable FilterParameters filterParameters) {
        StringBuilder sqlBuilder = new StringBuilder();
        Map<String, Object> parameters = new HashMap<>();

        sqlBuilder.append("SELECT * FROM campsites c WHERE TRUE");

        if (filterParameters != null) {
            // Only add conditions if the corresponding filter values are non-null and not empty
            if (isNotEmpty(filterParameters.getTextQuery())) {
                sqlBuilder.append(" AND LOWER(name) LIKE :name_like");
                parameters.put("name_like", "%" + filterParameters.getTextQuery() + "%");
            }
            if (isNotEmpty(filterParameters.getRegionsAnyOf())) {
                sqlBuilder.append(" AND LOWER(region) IN (:regions)");
                parameters.put("regions", filterParameters.getRegionsAnyOf());
            }
            if (isNotEmpty(filterParameters.getActivitiesAnyOf())) {
                sqlBuilder.append(" AND EXISTS (SELECT 1 FROM json_each(c.activities) a WHERE LOWER(a.value) IN (:activities))");
                parameters.put("activities", filterParameters.getActivitiesAnyOf());
            }
            if (isNotEmpty(filterParameters.getFacilitiesAnyOf())) {
                sqlBuilder.append(" AND EXISTS (SELECT 1 FROM json_each(c.facilities) v WHERE LOWER(v.value) IN (:facilities))");
                parameters.put("facilities", filterParameters.getFacilitiesAnyOf());
            }
            if (isNotEmpty(filterParameters.getAccessByAnyOf())) {
                sqlBuilder.append(" AND EXISTS (SELECT 1 FROM json_each(c.accessible_vehicles) v WHERE LOWER(v.value) IN (:accessibleVehicles))");
                parameters.put("accessibleVehicles", filterParameters.getAccessByAnyOf());
            }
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



        List<Map<String, Object>> batchParameters = campsites.stream()
                .map(campsite -> {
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
                })
                .toList();

        database.runBatchedSql(sql, batchParameters);
    }

    @Override
    public void deleteCampsites(List<Campsite> campsites) {
        // language=SQLite
        String sql = "DELETE FROM campsites WHERE camp_id = :camp_id";

        List<Map<String, Object>> batchParameters = campsites.stream()
                .map(campsite -> Map.<String, Object>of("camp_id", campsite.getObjectId()))
                .toList();

        database.runBatchedSql(sql, batchParameters);
    }

    @Override
    public List<WalkingRoute> getWalkingRoutes(@Nullable FilterParameters filterParameters) {
        StringBuilder sqlBuilder = new StringBuilder();
        Map<String, Object> parameters = new HashMap<>();

        sqlBuilder.append("SELECT * FROM walking_routes c WHERE TRUE");

        if (filterParameters != null) {
            // Only add conditions if the corresponding filter values are non-null and not empty
            if (isNotEmpty(filterParameters.getTextQuery())) {
                sqlBuilder.append(" AND LOWER(name) LIKE :name_like");
                parameters.put("name_like", "%" + filterParameters.getTextQuery() + "%");
            }
            if (isNotEmpty(filterParameters.getRegionsAnyOf())) {
                sqlBuilder.append(" AND LOWER(region) IN (:regions)");
                parameters.put("regions", filterParameters.getRegionsAnyOf());
            }
            if (isNotEmpty(filterParameters.getMinLength())) {
                sqlBuilder.append(" AND length >= :minLength\n");
                parameters.put("minLength", filterParameters.getMinLength());
            }
            if (isNotEmpty(filterParameters.getMaxLength())) {
                sqlBuilder.append(" AND length <= :maxLength\n");
                parameters.put("maxLength", filterParameters.getMaxLength());
            }
            if (isNotEmpty(filterParameters.getDifficultiesAnyOf())) {
                sqlBuilder.append(" AND difficulty IN (:difficulties)\n");
                parameters.put("difficulties", filterParameters.getDifficultiesAnyOf().stream().map(Enum::name).toList());
            }
        }

        return database.querySql(sqlBuilder.toString(), parameters, new WalkingRouteResultSetHandler());

    }

    @Override
    public void saveWalkingRoutes(List<WalkingRoute> walkingRoutes) {
        // language=SQLite
        String sql = """ 
                    INSERT OR REPLACE INTO walking_routes (
                        route_id, name, description, latitude,longitude, route, webpage, thumbnail,
                        region,difficulty, minTime, maxTime, length, routeType
                    ) VALUES (
                        :objectId, :name, :description, :latitude, :longitude, :route, :webpage, :thumbnail,
                        :region, :difficulty, :minTime, :maxTime, :length, :routeType
                    )
                """;
        List<Map<String, Object>> batchParameters = walkingRoutes.stream()
                .map(walkingRoute -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("objectId", walkingRoute.getObjectId());
                    map.put("name", walkingRoute.getName());
                    map.put("description", walkingRoute.getDescription());
                    map.put("latitude", walkingRoute.getLocation().getLatitude());
                    map.put("longitude", walkingRoute.getLocation().getLongitude());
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
    public void deleteWalkingRoutes(List<WalkingRoute> walkingRoutes) {
        // language=SQLite
        String sql = "DELETE FROM walking_routes WHERE route_id = :route_id";

        List<Map<String, Object>> batchParameters = walkingRoutes.stream()
                .map(walkingRoute -> Map.<String, Object>of("route_id", walkingRoute.getObjectId()))
                .toList();

        database.runBatchedSql(sql, batchParameters);
    }

    @Override
    public List<CulturalContent> getCulturalContent(MapPoint point) {
        StringBuilder sqlBuilder = new StringBuilder();
        Map<String, Object> parameters = new HashMap<>();
        sqlBuilder.append("SELECT * FROM cultural_content WHERE TRUE");

        if (point instanceof WalkingRoute) {
            sqlBuilder.append(" AND walking_route = :objectId");
            parameters.put("objectId", point.getObjectId());
        } else if (point instanceof Campsite) {
            sqlBuilder.append(" AND campsite = :objectId");
            parameters.put("objectId", point.getObjectId());
        } else if (point instanceof Hut) {
            sqlBuilder.append(" AND hut = :objectId");
            parameters.put("objectId", point.getObjectId());
        }
        return database.querySql(sqlBuilder.toString(), parameters, new CulturalContentSetHandler());
    }

    @Override
    public List<CulturalContent> getAllCulturalContent() {
        return database.querySql("SELECT * FROM cultural_content", new HashMap<>(), new CulturalContentSetHandler());
    }

    @Override
    public void saveCulturalContent(MapPoint point, CulturalContent culturalContent) {
        // language=SQLite
        String sql = """
                INSERT OR REPLACE INTO cultural_content (
                    content_id, image, text_info, url, campsite, hut, walking_route
                ) VALUES ( :objectId, :image, :textInfo, :url, :campsite, :hut, :walking_route)
                """;
        List<CulturalContent> culturalContents = List.of(culturalContent);
        List<Map<String, @Nullable Object>> batchParameters = culturalContents.stream()
                .map(culturalcontent -> {
                    Map<String, @Nullable Object> map = new HashMap<>();
                    map.put("objectId", culturalContent.getId());
                    map.put("image", culturalContent.getImage());
                    map.put("textInfo", culturalContent.getInfo());
                    map.put("url", culturalContent.getUrl());
                    map.put("campsite", point instanceof Campsite ? point.getObjectId() : null);
                    map.put("hut", point instanceof Hut ? point.getObjectId() : null);
                    map.put("walking_route", point instanceof WalkingRoute ? point.getObjectId() : null);
                    return map;
                }).toList();
        database.runBatchedSql(sql, batchParameters);
    }

    @Override
    public CulturalContent saveNewCulturalContent(MapPoint point, String image, String info, String url) {
        // language=SQLite
        String sql = """
                     INSERT OR REPLACE INTO cultural_content (
                                 image, text_info, url, campsite, hut, walking_route
                                ) VALUES ( :image, :textInfo, :url, :campsite, :hut, :walking_route)
                     """;

        Map<String, @Nullable Object> parameters = new HashMap<>();
        parameters.put("image", image);
        parameters.put("textInfo", info);
        parameters.put("url", url);
        parameters.put("campsite", point instanceof Campsite ? point.getObjectId() : null);
        parameters.put("hut", point instanceof Hut ? point.getObjectId() : null);
        parameters.put("walking_route", point instanceof WalkingRoute ? point.getObjectId() : null);

        int newCulturalContentId = database.insertAndGetId(sql, parameters);

        return new CulturalContent(
                newCulturalContentId,
                image,
                info,
                url
        );
    }


    @Override
    public void deleteCulturalContent(CulturalContent culturalContent) {
        // language=SQLite
        String sql = "DELETE FROM cultural_content WHERE content_id = :content_id";

        List<Map<String, Object>> batchParameters = List.of(Map.of("content_id", culturalContent.getId()));
        database.runBatchedSql(sql, batchParameters);
    }


    @Override
    public List<Trip> getTrips() {
        // language=SQLite
        String sql = """
                SELECT t.*, r.*, r.name AS route_name
                FROM trips t
                JOIN walking_routes r ON t.walking_route = r.route_id
                """;

        Map<String, Object> parameters = new HashMap<>();

        return database.querySql(sql, parameters, new TripResultSetHandler());
    }


    @Override
    public void saveTrip(Trip trip) {
        // language=SQLite
        String sql = """
                UPDATE trips SET
                    trip_name = :tripName,
                    gear_list = :gearList,
                    notes = :notes,
                    start_date = :startDate,
                    end_date = :endDate
               WHERE trip_id = :tripId
               """;


        Map<String, Object> parameters = new HashMap<>();
        parameters.put("tripId", trip.getId());
        parameters.put("tripName", trip.getTripName());
        parameters.put("gearList", JsonConverter.mapToJsonString(trip.getGear()));
        parameters.put("notes", trip.getNotes());
        parameters.put("startDate", trip.getStartDate().toString());
        parameters.put("endDate", trip.getEndDate().toString());

        database.runSql(sql, parameters);
    }

    @Override
    public Trip saveNewTrip(String tripName, LocalDate startDate, LocalDate endDate, MapPoint destination) {
        int routeId = destination.getObjectId();
        // language=SQLite
        String sql = """
                INSERT INTO trips (trip_name, start_date, end_date, walking_route)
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

    @Override
    public void deleteTrip(Trip trip) {
        // language=SQLite
        String sql = "DELETE FROM trips WHERE trip_id = :trip_id";
        Map<String, Object> parameters = Map.of("trip_id", trip.getId());
        database.runSql(sql, parameters);
    }

    /**
     * Util methods to check if a collection is null or empty
     */
    private boolean isNotEmpty(@Nullable Collection<?> collection) {
        return collection != null && !collection.isEmpty();
    }

    /**
     * Util methods to check if a string is null or empty
     */
    private boolean isNotEmpty(@Nullable String s) {
        return s != null && !s.isEmpty();
    }

    /**
     * Util methods to check if a Double is null, NaN or Infinite
     */
    private boolean isNotEmpty(@Nullable Double s) {
        return s != null && !s.isInfinite() && !s.isNaN();
    }


}
// spotless:on