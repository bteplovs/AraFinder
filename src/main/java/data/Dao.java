package data;

import filter.FilterParameters;

import java.util.List;
import java.util.Map;

/**
 * The base interface for all data access objects.
 */
public interface Dao {
    /**
     * @param filterParameters Filter parameters to filter the list of huts by. Pass null for no filtering
     * @return The filtered list of huts. There is no guarantee that this is mutable, so copy it if you wish to mutate it.
     */
    List<Hut> getHuts(FilterParameters filterParameters);

    /**
     * @param filterParameters Filter parameters to filter the list of campsites by. Pass null for no filtering
     * @return The filtered list of campsites. There is no guarantee that this is mutable, so copy it if you wish to mutate it.
     */
    List<Campsite> getCampsites(FilterParameters filterParameters);

    /**
     * @param filterParameters Filter parameters to filter the list of map points by. Pass null for no filtering.
     * @return The filtered list of map points. There is no guarantee that this is mutable, so copy it if you wish to mutate it.
     */
    default List<? extends MapPoint> getPoints(FilterParameters filterParameters) {
        return new ConcatList<>(getHuts(filterParameters), getCampsites(filterParameters));
    }

    /**
     * @param filterParameters Filter parameters to filter the list of walking routes by. Pass null for no filtering.
     * @return The filtered list of walking routes. There is no guarantee that this is mutable, so copy it if you wish to mutate it.
     */
    List<WalkingRoute> getWalkingRoutes(FilterParameters filterParameters);

    /**
     * @param filterParameters Filter parameters to filter the list of routes by. Pass null for no filtering.
     * @return The filtered list of routes. There is no guarantee that this is mutable, so copy it if you wish to mutate it.
     */
    default List<? extends MapRoute> getRoutes(FilterParameters filterParameters) {
        return getWalkingRoutes(filterParameters);
    }

    /**
     * @param filterParameters Filter parameters to filter points by. Pass null for no filtering.
     * @return A map of points that match the filter to the cultural content for that point, or null if no content exists.
     */
    Map<? extends MapPoint, CulturalContent> getPointsWithCulturalContent(FilterParameters filterParameters);

    /**
     * @param filterParameters Filter parameters to filter routes by. Pass null for no filtering.
     * @return A map of routes that match the filter to the cultural content for that route, or null if no content exists.
     */
    Map<? extends MapRoute, CulturalContent> getRoutesWithCulturalContent(FilterParameters filterParameters);

    /**
     * @return The cultural content for the provided point, or null if no content exists.
     */
    default CulturalContent getCulturalContent(MapPoint point) {
        return getPointsWithCulturalContent(null).get(point);
    }

    /**
     * @return The cultural content for the provided route, or null if no content exists.
     */
    default CulturalContent getCulturalContent(MapRoute route) {
        return getRoutesWithCulturalContent(null).get(route);
    }

    /**
     * @return All current cultural content. There is no guarantee that this list is mutable, so copy it if you wish to mutate it.
     */
    List<CulturalContent> getAllCulturalContent();

    /**
     * @return All currently saved trips.
     */
    List<Trip> getTrips();


    /**
     * Saves the provided list of huts.
     * Any huts that have an id that already exist will be overridden, and any that do not exist will be added.
     */
    void saveHuts(List<Hut> huts);

    /**
     * Saves the provided list of campsites.
     * Any campsites that have an id that already exists will be overridden, and any that do not exist will be added.
     */
    void saveCampsites(List<Campsite> campsites);

    /**
     * Saves the provided list of walking routes.
     * Any walking routes that have an id that already exists will be overridden, and any that do not exist will be added.
     */
    void saveWalkingRoutes(List<WalkingRoute> walkingRoutes);

    /**
     * @param trip The trip to save. Will override another trip with the same id, if it exists.
     */
    void saveTrip(Trip trip);

    /**
     * @param point The point which this cultural content is for.
     * @param culturalContent The cultural content to save. Will override any cultural content at this point.
     */
    void saveCulturalContent(MapPoint point, CulturalContent culturalContent);

    /**
     * @param route The route which this cultural content is for.
     * @param culturalContent The cultural content to save. Will override any cultural content at this point.
     */
    void saveCulturalContent(MapRoute route, CulturalContent culturalContent);

    /**
     * @param huts A list of huts to delete.
     */
    void deleteHuts(List<Hut> huts);

    /**
     * @param campsites A list of campsites to delete
     */
    void deleteCampsites(List<Campsite> campsites);

    /**
     * @param walkingRoutes A list of walking routes to delete
     */
    void deleteWalkingRoutes(List<WalkingRoute> walkingRoutes);

    /**
     * @param point The point at which to delete the associated cultural content.
     */
    void deleteCulturalContent(MapPoint point);

    /**
     * @param route The route at which to delete the associated cultural content.
     */
    void deleteCulturalContent(MapRoute route);

    /**
     * @param trip The trip to delete.
     */
    void deleteTrip(Trip trip);
}
