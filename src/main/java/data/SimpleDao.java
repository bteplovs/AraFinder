package data;

import filter.FilterParameters;
import org.apache.commons.lang3.NotImplementedException;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A simple Dao implementation that just keeps everything in memory in lists and maps. Is not very efficient,
 * so do not use with large sets of data.
 * <br>
 * <br>
 * <h2>IMPORTANT NOTE:</h2>
 * <b>Does not currently follow the contract of {@link Dao} due to lack of implementations
 * for some classes, notably the save methods do not respect overwriting if the id is the same due a lack of such an
 * id (except for walking routes). This should be fixed and this note removed once those classes are implemented.
 * Also does not have any filtering implemented due to a lack of implementation of that.</b>
 * @see Dao
 */
public final class SimpleDao implements Dao {
    private final List<Hut> huts;
    private final List<Campsite> campsites;
    private final List<WalkingRoute> walkingRoutes;
    private final Map<Hut, ArrayList<CulturalContent>> hutContent;
    private final Map<Campsite, ArrayList<CulturalContent>> campsiteContent;
    private final Map<WalkingRoute, ArrayList<CulturalContent>> walkingRouteContent;
    private final List<Trip> trips;
    private int currentMaxTripId = 0;

    /** Make a new empty SimpleDao, with no data */
    public SimpleDao() {
        huts = new ArrayList<>();
        campsites = new ArrayList<>();
        walkingRoutes = new ArrayList<>();
        hutContent = new HashMap<>();
        campsiteContent = new HashMap<>();
        walkingRouteContent = new HashMap<>();
        trips = new ArrayList<>();
    }

    @Override
    public List<Hut> getHuts(FilterParameters filterParameters) {
        if (filterParameters == null)
            return Collections.unmodifiableList(huts);
        throw new NotImplementedException();
    }

    @Override
    public List<Campsite> getCampsites(FilterParameters filterParameters) {
        if (filterParameters == null)
            return Collections.unmodifiableList(campsites);
        throw new NotImplementedException();
    }

    @Override
    public List<WalkingRoute> getWalkingRoutes(FilterParameters filterParameters) {
        if (filterParameters == null)
            return Collections.unmodifiableList(walkingRoutes);
        throw new NotImplementedException();
    }

    @Override
    public List<CulturalContent> getCulturalContent(MapPoint point) {
        if (point instanceof Hut hut)
            return hutContent.get(hut);
        if (point instanceof Campsite campsite)
            return campsiteContent.get(campsite);
        throw new IllegalStateException("Unknown subclass of MapPoint: " + point.getClass());
    }

    @Override
    public List<CulturalContent> getCulturalContent(MapRoute route) {
        if (route instanceof WalkingRoute walkingRoute)
            return walkingRouteContent.get(walkingRoute);
        throw new IllegalStateException("Unknown subclass of MapRoute: " + route.getClass());
    }

    @Override
    public List<CulturalContent> getAllCulturalContent() {
        List<ArrayList<CulturalContent>> culturalArrays =  Stream.concat(Stream.concat(
                    hutContent.values().stream(),
                    campsiteContent.values().stream()
                ), walkingRouteContent.values().stream()
        ).toList();
        List<CulturalContent> culturalContents = culturalArrays.stream()
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        return culturalContents;
    }

    @Override
    public List<Trip> getTrips() {
        return Collections.unmodifiableList(trips);
    }

    @Override
    public void saveHuts(List<Hut> newHuts) {
        this.huts.removeIf(ht1 -> newHuts.stream().anyMatch(ht2 -> ht2.equals(ht1)));
        this.huts.addAll(newHuts);
    }

    @Override
    public void saveCampsites(List<Campsite> newCampsites) {
        this.campsites.removeIf(cm1 -> newCampsites.stream().anyMatch(cm2 -> cm2.equals(cm1)));
        this.campsites.addAll(newCampsites);
    }

    @Override
    public void saveWalkingRoutes(List<WalkingRoute> newWalkingRoutes) {
        this.walkingRoutes.removeIf(wr1 -> newWalkingRoutes.stream().anyMatch(wr2 -> wr2.getObjectId() == wr1.getObjectId()));
        this.walkingRoutes.addAll(newWalkingRoutes);
    }

    @Override
    public void saveTrip(Trip trip) {
        this.trips.removeIf(trip::equals);
        this.trips.add(trip);
    }

    @Override
    public Trip saveNewTrip(String tripName, LocalDate startDate, LocalDate endDate, MapPoint destination) {
        Trip trip = new Trip(currentMaxTripId++, tripName, startDate, endDate, "", new HashMap<>(), destination);
        this.trips.add(trip);
        return trip;
    }

    @Override
    public void saveCulturalContent(MapPoint point, CulturalContent culturalContent) {
        if (point instanceof Hut hut)
            if (hutContent.containsKey(hut)) {
                ArrayList<CulturalContent> newCulturalContent = hutContent.get(hut);
                newCulturalContent.add(culturalContent);
                hutContent.put(hut, newCulturalContent);
            } else {
                ArrayList<CulturalContent> newCulturalContent = new ArrayList<>();
                newCulturalContent.add(culturalContent);
                hutContent.put(hut, newCulturalContent);
            }
        else if (point instanceof Campsite campsite)
            // campsiteContent.put(campsite, culturalContent);
            if (campsiteContent.containsKey(campsite)) {
                ArrayList<CulturalContent> newCulturalContent = campsiteContent.get(campsite);
                newCulturalContent.add(culturalContent);
                campsiteContent.put(campsite, newCulturalContent);
            } else {
                ArrayList<CulturalContent> newCulturalContent = new ArrayList<>();
                newCulturalContent.add(culturalContent);
                campsiteContent.put(campsite, newCulturalContent);
            }
        else {
                throw new IllegalStateException("Unknown subclass of MapPoint: " + point.getClass());
            }
    }

    @Override
    public void saveCulturalContent(MapRoute route, CulturalContent culturalContent) {
        if (route instanceof WalkingRoute walkingRoute)
            if (walkingRouteContent.containsKey(walkingRoute)) {
                ArrayList<CulturalContent> newCulturalContent = walkingRouteContent.get(walkingRoute);
                newCulturalContent.add(culturalContent);
                walkingRouteContent.put(walkingRoute,  newCulturalContent);
            } else {
                ArrayList<CulturalContent> newCulturalContent = new ArrayList<>();
                newCulturalContent.add(culturalContent);
                walkingRouteContent.put((WalkingRoute) route, newCulturalContent);
            }
        else {
            throw new IllegalStateException("Unknown subclass of MapRoute: " + route.getClass());
        }
    }

    @Override
    public void deleteHuts(List<Hut> hutsToRemove) {
        huts.removeIf(ht1 -> hutsToRemove.stream().anyMatch(ht2 -> ht2.equals(ht1)));
    }

    @Override
    public void deleteCampsites(List<Campsite> campsitesToRemove) {
        campsites.removeIf(cm1 -> campsitesToRemove.stream().anyMatch(cm2 -> cm2.equals(cm1)));
    }

    @Override
    public void deleteWalkingRoutes(List<WalkingRoute> walkingRoutesToRmove) {
        walkingRoutes.removeIf(wr1 -> walkingRoutesToRmove.stream().anyMatch(wr2 -> wr2.getObjectId() == wr1.getObjectId()));
    }

    @Override
    public void deleteCulturalContent(MapPoint point) {
        if (point instanceof Hut hut)
            hutContent.remove(hut);
        else if (point instanceof Campsite campsite)
            campsiteContent.remove(campsite);
        else
            throw new IllegalStateException("Unknown subclass of MapPoint: " + point.getClass());
    }

    @Override
    public void deleteCulturalContent(MapRoute route) {
        if (route instanceof WalkingRoute walkingRoute)
            walkingRouteContent.remove(walkingRoute);
        else
            throw new IllegalStateException("Unknown subclass of MapRoute: " + route.getClass());
    }

    @Override
    public void deleteTrip(Trip trip) {
        trips.remove(trip);
    }
}
