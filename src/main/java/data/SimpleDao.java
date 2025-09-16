package data;

import filter.FilterParameters;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A simple Dao implementation that just keeps everything in memory in lists and maps. Is not very efficient,
 * so do not use with large sets of data.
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

        Stream<Hut> stream = huts.stream();

        stream = subset(stream, filterParameters.getFacilitiesAnyOf(), Hut::getFacilities);
        stream = anyOf(stream, filterParameters.getRegionsAnyOf(), Hut::getRegion);
        stream = contains(stream, filterParameters.getTextQuery(), Hut::getName);

        return stream.toList();
    }

    @Override
    public List<Campsite> getCampsites(FilterParameters filterParameters) {
        if (filterParameters == null)
            return Collections.unmodifiableList(campsites);

        Stream<Campsite> stream = campsites.stream();

        stream = SimpleDao.subset(stream, filterParameters.getFacilitiesAnyOf(), Campsite::getFacilities);
        stream = subset(stream, filterParameters.getActivitiesAnyOf(), Campsite::getActivities);
        stream = anyOf(stream, filterParameters.getRegionsAnyOf(), Campsite::getRegion);
        stream = contains(stream, filterParameters.getTextQuery(), Campsite::getName);

        return stream.toList();
    }

    @Override
    public List<WalkingRoute> getWalkingRoutes(FilterParameters filterParameters) {
        if (filterParameters == null)
            return Collections.unmodifiableList(walkingRoutes);

        Stream<WalkingRoute> stream = walkingRoutes.stream();

        if (filterParameters.getDifficultiesAnyOf() != null && !filterParameters.getDifficultiesAnyOf().isEmpty()) {
            Set<Difficulty> difficulties = filterParameters.getDifficultiesAnyOf().stream()
                    .map(s -> s.toUpperCase(Locale.ROOT))
                    .map(Difficulty::valueOf)
                    .collect(Collectors.toCollection(() -> EnumSet.noneOf(Difficulty.class)));
            stream = stream.filter(t -> difficulties.contains(t.getDifficulty()));
        }

        if (filterParameters.getMinDistance() != null) {
            stream = stream.filter(wr -> wr.getLength() >= filterParameters.getMinDistance());
        }

        if (filterParameters.getMaxDistance() != null) {
            stream = stream.filter(wr -> wr.getLength() <= filterParameters.getMaxDistance());
        }

        return stream.toList();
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
        // Using Stream.concat to concatenate various streams before converting to list of cultural Contents, Used Claude AI to help in debugging.
        List<CulturalContent> culturalContents =  Stream.concat(Stream.concat(
                    hutContent.values().stream().flatMap(Collection::stream),
                    campsiteContent.values().stream().flatMap(Collection::stream)
                ), walkingRouteContent.values().stream().flatMap(Collection::stream)
        ).toList();

        return culturalContents;
    }

    @Override
    public List<Trip> getTrips() {
        return Collections.unmodifiableList(trips);
    }

    @Override
    public void saveHuts(List<Hut> newHuts) {
        this.huts.removeIf(ht1 -> newHuts.stream().anyMatch(ht2 -> ht2.getObjectId() == ht1.getObjectId()));
        this.huts.addAll(newHuts);
    }

    @Override
    public void saveCampsites(List<Campsite> newCampsites) {
        this.campsites.removeIf(cm1 -> newCampsites.stream().anyMatch(cm2 -> cm2.getObjectId() == cm1.getObjectId()));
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
        if (point instanceof Hut hut) {
            hutContent.computeIfAbsent(hut, h -> new ArrayList<>()).add(culturalContent);

        }
        else if (point instanceof Campsite campsite)
            // campsiteContent.put(campsite, culturalContent);
            campsiteContent.computeIfAbsent(campsite, h -> new ArrayList<>()).add(culturalContent);
        else {
                throw new IllegalStateException("Unknown subclass of MapPoint: " + point.getClass());
            }
    }

    @Override
    public void saveCulturalContent(MapRoute route, CulturalContent culturalContent) {
        if (route instanceof WalkingRoute walkingRoute)
            walkingRouteContent.computeIfAbsent(walkingRoute, h -> new ArrayList<>()).add(culturalContent);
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

    /**
     * Filters a stream by if values contained by its objects contain all of a set of values.
     * @param <T> The type held by the stream
     * @param <V> The type of the object being compared
     * @param stream The stream to be filtered
     * @param allOf The collection that has the values that must be held by T
     * @param valueExtractor A function to extract the collection of values from the objects contained in the stream
     * @return A (possibly filtered) stream, may be the same as the stream passed in to {@code stream}
     */
    private static <T, V> Stream<T> subset(Stream<T> stream, @Nullable Collection<V> allOf, Function<T, Collection<V>> valueExtractor) {
        if (allOf != null && !allOf.isEmpty()) {
            stream = stream.filter(t -> valueExtractor.apply(t).containsAll(allOf));
        }
        return stream;
    }

    /**
     * Filters a stream by if values contained by its objects match any of a collection of values.
     * @param <T> The type held by the stream
     * @param <V> The type of the object being compared
     * @param stream The stream to be filtered
     * @param anyOf The collection that has all values to try match against
     * @param valueExtractor A function to extract the value from the objects contained in the stream
     * @return A (possibly filtered) stream, may be the same as the stream passed in to {@code stream}
     */
    private static <T, V> Stream<T> anyOf(Stream<T> stream, @Nullable Collection<V> anyOf, Function<T, V> valueExtractor) {
        if (anyOf != null && !anyOf.isEmpty()) {
            stream = stream.filter(t -> anyOf.stream().anyMatch(valueExtractor.apply(t)::equals));
        }
        return stream;
    }

    /**
     * Filter a stream by if a particular string held by its objects contains a substring
     * @param <T> The type held by the stream
     * @param stream The stream to filter
     * @param toMatch The string to check
     * @param valueExtractor A function to extract the string from the objects contained in the stream
     * @return A (possibly filtered) stream, may be the same as the stream passed in to {@code stream}
     */
    private static <T> Stream<T> contains(Stream<T> stream, @Nullable String toMatch, Function<T, String> valueExtractor) {
        if (toMatch != null && !toMatch.isEmpty()) {
            stream = stream.filter(t -> valueExtractor.apply(t).contains(toMatch));
        }
        return stream;
    }
}
