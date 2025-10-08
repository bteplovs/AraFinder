package data;

import data.model.Campsite;
import data.model.CulturalContent;
import data.model.Hut;
import data.model.MapPoint;
import data.model.MapRoute;
import data.model.Trip;
import data.model.WalkingRoute;
import filter.FilterParameters;
import java.time.LocalDate;
import java.util.List;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * The base interface for all data access objects.
 */
@Deprecated
@NotNullByDefault
public interface Dao {
    /**
     * @param filterParameters Filter parameters to filter the list of huts by. Pass null for no filtering
     * @return The filtered list of huts. There is no guarantee that this is mutable, so copy it if you wish to mutate it.
     */
    List<Hut> getHuts(@Nullable FilterParameters filterParameters);

    /**
     * @param filterParameters Filter parameters to filter the list of campsites by. Pass null for no filtering
     * @return The filtered list of campsites. There is no guarantee that this is mutable, so copy it if you wish to mutate it.
     */
    List<Campsite> getCampsites(@Nullable FilterParameters filterParameters);

    /**
     * @param filterParameters Filter parameters to filter the list of map points by. Pass null for no filtering.
     * @return The filtered list of map points. There is no guarantee that this is mutable, so copy it if you wish to mutate it.
     */
    default List<? extends MapPoint> getPoints(@Nullable FilterParameters filterParameters) {
        return new ConcatList<>(getHuts(filterParameters), getCampsites(filterParameters));
    }

    /**
     * @param filterParameters Filter parameters to filter the list of walking routes by. Pass null for no filtering.
     * @return The filtered list of walking routes. There is no guarantee that this is mutable, so copy it if you wish to mutate it.
     */
    List<WalkingRoute> getWalkingRoutes(@Nullable FilterParameters filterParameters);

    /**
     * @param filterParameters Filter parameters to filter the list of routes by. Pass null for no filtering.
     * @return The filtered list of routes. There is no guarantee that this is mutable, so copy it if you wish to mutate it.
     */
    default List<? extends MapRoute> getRoutes(@Nullable FilterParameters filterParameters) {
        return getWalkingRoutes(filterParameters);
    }

    /**
     * @return A list of cultural content for the provided point, or null if no content exists.
     */
    @Nullable
    List<CulturalContent> getCulturalContent(MapPoint point);

    /**
     * @return A list of all current cultural content. There is no guarantee that this list is mutable, so copy it if you wish to mutate it.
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
     * Save a new trip to the database
     * @return The new trip instance with a guaranteed new unique Id
     */
    Trip saveNewTrip(String tripName, LocalDate startDate, LocalDate endDate, MapPoint destination);

    /**
     * @param point The point which this cultural content is for.
     * @param culturalContent The cultural content to save.
     */
    void saveCulturalContent(MapPoint point, CulturalContent culturalContent);

    /**
     * Saves a new piece of cultural content
     * @return a new CulturalContent instance with a guaranteed new unique Id
     */
    CulturalContent saveNewCulturalContent(MapPoint point, String image, String info, String url);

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
     * @param culturalContent The Cultural Content which to delete
     */
    void deleteCulturalContent(CulturalContent culturalContent);

    /**
     * @param trip The trip to delete.
     */
    void deleteTrip(Trip trip);
}
