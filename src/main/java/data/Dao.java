package data;

import filter.FilterParameters;

import java.util.List;
import java.util.Map;

/**
 * The base interface for all data access objects.
 */
public interface Dao {
    List<Hut> getHuts(FilterParameters filterParameters);

    List<Campsite> getCampsites(FilterParameters filterParameters);

    default List<? extends MapPoint> getPoints(FilterParameters filterParameters) {
        return new ConcatList<>(getHuts(filterParameters), getCampsites(filterParameters));
    }

    List<WalkingRoute> getWalkingRoutes(FilterParameters filterParameters);

    default List<? extends MapRoute> getRoutes(FilterParameters filterParameters) {
        return getWalkingRoutes(filterParameters);
    }

    // TODO: These need some thinking about. Namely if this is the best way to interact with them, or if we want
    //       methods more like getCulturalContent(MapPoint)
    Map<? extends MapPoint, CulturalContent> getPointsWithCulturalContent(FilterParameters filterParameters);

    Map<? extends MapRoute, CulturalContent> getRoutesWithCulturalContent(FilterParameters filterParameters);

    void saveHuts(List<Hut> huts);

    void saveCampsites(List<Campsite> campsites);

    void saveWalkingRoutes(List<WalkingRoute> walkingRoutes);

    void getTrips();

    void saveTrip(Trip trip);

}
