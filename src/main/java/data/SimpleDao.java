package data;

import data.model.Campsite;
import data.model.CulturalContent;
import data.model.Difficulty;
import data.model.Hut;
import data.model.MapPoint;
import data.model.Trip;
import data.model.WalkingRoute;
import filter.FilterParameters;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * A simple Dao implementation that just keeps everything in memory in lists and maps.
 * Useful for testing and as a just-in-case backup.
 *
 * @see Dao
 */
@Deprecated
@NotNullByDefault
public class SimpleDao implements Dao {
    private final List<Hut> huts;
    private final List<Campsite> campsites;
    private final List<WalkingRoute> walkingRoutes;
    private final Map<MapPoint, ArrayList<CulturalContent>> culturalContent;
    private final List<Trip> trips;
    private int currentMaxTripId = 0;
    private int currentMaxCulturalId = 0;
    private int currentMaxHutId = 0;
    private int currentMaxCampsiteId = 0;

    /**
     * Make a new empty SimpleDao, with no data
     */
    public SimpleDao() {
        huts = new ArrayList<>();
        campsites = new ArrayList<>();
        walkingRoutes = new ArrayList<>();
        culturalContent = new HashMap<>();
        trips = new ArrayList<>();
    }

    @Override
    public List<Hut> getHuts(@Nullable FilterParameters filterParameters) {
        if (filterParameters == null) return Collections.unmodifiableList(huts);

        Stream<Hut> stream = huts.stream();

        stream = subset(stream, filterParameters.getFacilitiesAnyOf(), Hut::getFacilities);
        stream = anyOf(stream, filterParameters.getRegionsAnyOf(), Hut::getRegion);
        stream = contains(stream, filterParameters.getTextQuery(), Hut::getName);

        return stream.toList();
    }

    @Override
    public List<Campsite> getCampsites(@Nullable FilterParameters filterParameters) {
        if (filterParameters == null) return Collections.unmodifiableList(campsites);

        Stream<Campsite> stream = campsites.stream();

        stream = subset(stream, filterParameters.getFacilitiesAnyOf(), Campsite::getFacilities);
        stream = subset(stream, filterParameters.getActivitiesAnyOf(), Campsite::getActivities);
        stream = anyOf(stream, filterParameters.getRegionsAnyOf(), Campsite::getRegion);
        stream = contains(stream, filterParameters.getTextQuery(), Campsite::getName);

        return stream.toList();
    }

    @Override
    public List<WalkingRoute> getWalkingRoutes(@Nullable FilterParameters filterParameters) {
        if (filterParameters == null) return Collections.unmodifiableList(walkingRoutes);

        Stream<WalkingRoute> stream = walkingRoutes.stream();

        stream = contains(stream, filterParameters.getTextQuery(), WalkingRoute::getName);

        if (filterParameters.getDifficultiesAnyOf() != null
                && !filterParameters.getDifficultiesAnyOf().isEmpty()) {
            Set<Difficulty> difficulties = filterParameters.getDifficultiesAnyOf();
            stream = stream.filter(t -> difficulties.contains(t.getDifficulty()));
        }

        if (filterParameters.getMinLength() != null) {
            stream = stream.filter(wr -> wr.getLength() >= filterParameters.getMinLength());
        }

        if (filterParameters.getMaxLength() != null) {
            stream = stream.filter(wr -> wr.getLength() <= filterParameters.getMaxLength());
        }

        return stream.toList();
    }

    @Override
    public List<CulturalContent> getCulturalContent(MapPoint point) {
        return culturalContent.get(point);
    }

    @Override
    public List<CulturalContent> getAllCulturalContent() {
        // Using Stream.concat to concatenate various streams before converting to list of cultural
        // Contents, Used Claude AI to help in debugging.
        return culturalContent.values().stream().flatMap(Collection::stream).toList();
    }

    @Override
    public List<Trip> getTrips() {
        return Collections.unmodifiableList(trips);
    }

    @Override
    public void saveHuts(List<Hut> newHuts) {
        this.huts.removeIf(
                ht1 -> newHuts.stream().anyMatch(ht2 -> ht2.getObjectId() == ht1.getObjectId()));
        this.huts.addAll(
                newHuts.stream()
                        .map(
                                (hut) ->
                                        hut.getObjectId() == -1
                                                ? new Hut(
                                                        currentMaxHutId++,
                                                        hut.getName(),
                                                        hut.getDescription(),
                                                        hut.getLocation(),
                                                        hut.getWebpage(),
                                                        hut.getThumbnail(),
                                                        hut.getRegion(),
                                                        hut.isBookable(),
                                                        hut.getFacilities())
                                                : hut)
                        .toList());
    }

    @Override
    public void saveCampsites(List<Campsite> newCampsites) {
        this.campsites.removeIf(
                cm1 ->
                        newCampsites.stream()
                                .anyMatch(cm2 -> cm2.getObjectId() == cm1.getObjectId()));
        this.campsites.addAll(
                newCampsites.stream()
                        .map(
                                campsite ->
                                        campsite.getObjectId() == -1
                                                ? new Campsite(
                                                        currentMaxCampsiteId++,
                                                        campsite.getName(),
                                                        campsite.getDescription(),
                                                        campsite.getLocation(),
                                                        campsite.getWebpage(),
                                                        campsite.getThumbnail(),
                                                        campsite.getRegion(),
                                                        campsite.isBookable(),
                                                        campsite.getFacilities(),
                                                        campsite.getCategory(),
                                                        campsite.getActivities(),
                                                        campsite.getAccessibleVehicles())
                                                : campsite)
                        .toList());
    }

    @Override
    public void saveWalkingRoutes(List<WalkingRoute> newWalkingRoutes) {
        this.walkingRoutes.removeIf(
                wr1 ->
                        newWalkingRoutes.stream()
                                .anyMatch(wr2 -> wr2.getObjectId() == wr1.getObjectId()));
        this.walkingRoutes.addAll(newWalkingRoutes);
    }

    @Override
    public void saveTrip(Trip trip) {
        this.trips.removeIf(trip::equals);
        this.trips.add(trip);
    }

    @Override
    public Trip saveNewTrip(
            String tripName, LocalDate startDate, LocalDate endDate, MapPoint destination) {
        Trip trip =
                new Trip(
                        currentMaxTripId++,
                        tripName,
                        startDate,
                        endDate,
                        "",
                        new HashMap<>(),
                        (WalkingRoute) destination);
        this.trips.add(trip);
        return trip;
    }

    @Override
    public void saveCulturalContent(MapPoint point, CulturalContent culturalContent) {
        this.culturalContent.computeIfAbsent(point, p -> new ArrayList<>()).add(culturalContent);
    }

    @Override
    public CulturalContent saveNewCulturalContent(
            MapPoint point, String image, String info, String url) {
        CulturalContent culturalContent =
                new CulturalContent(currentMaxCulturalId++, image, info, url);
        saveCulturalContent(point, culturalContent);
        return culturalContent;
    }

    @Override
    public void deleteHuts(List<Hut> hutsToRemove) {
        huts.removeIf(
                ht1 ->
                        hutsToRemove.stream()
                                .anyMatch(ht2 -> ht1.getObjectId() == ht2.getObjectId()));
    }

    @Override
    public void deleteCampsites(List<Campsite> campsitesToRemove) {
        campsites.removeIf(
                cm1 ->
                        campsitesToRemove.stream()
                                .anyMatch(cm2 -> cm1.getObjectId() == cm2.getObjectId()));
    }

    @Override
    public void deleteWalkingRoutes(List<WalkingRoute> walkingRoutesToRmove) {
        walkingRoutes.removeIf(
                wr1 ->
                        walkingRoutesToRmove.stream()
                                .anyMatch(wr2 -> wr1.getObjectId() == wr2.getObjectId()));
    }

    @Override
    public void deleteCulturalContent(CulturalContent culturalContent) {
        for (ArrayList<CulturalContent> value : this.culturalContent.values()) {
            if (value.removeIf(cc -> cc.getId() == culturalContent.getId())) return;
        }
    }

    @Override
    public void deleteTrip(Trip trip) {
        trips.remove(trip);
    }

    /**
     * Filters a stream by if values contained by its objects contain all of a set of values.
     *
     * @param <T>            The type held by the stream
     * @param <V>            The type of the object being compared
     * @param stream         The stream to be filtered
     * @param allOf          The collection that has the values that must be held by T
     * @param valueExtractor A function to extract the collection of values from the objects contained in the stream
     * @return A (possibly filtered) stream, may be the same as the stream passed in to {@code stream}
     */
    private static <T, V> Stream<T> subset(
            Stream<T> stream,
            @Nullable Collection<V> allOf,
            Function<T, Collection<V>> valueExtractor) {
        if (allOf != null && !allOf.isEmpty()) {
            stream = stream.filter(t -> valueExtractor.apply(t).containsAll(allOf));
        }
        return stream;
    }

    /**
     * Filters a stream by if values contained by its objects match any of a collection of strings, ignoring case.
     *
     * @param <T>            The type held by the stream
     * @param stream         The stream to be filtered
     * @param anyOf          The collection that has all strings to try match against
     * @param valueExtractor A function to extract the value from the objects contained in the stream
     * @return A (possibly filtered) stream, may be the same as the stream passed in to {@code stream}
     */
    private static <T> Stream<T> anyOf(
            Stream<T> stream,
            @Nullable Collection<String> anyOf,
            Function<T, String> valueExtractor) {
        if (anyOf != null && !anyOf.isEmpty()) {
            stream =
                    stream.filter(
                            t ->
                                    anyOf.stream()
                                            .anyMatch(valueExtractor.apply(t)::equalsIgnoreCase));
        }
        return stream;
    }

    /**
     * Filter a stream by if a particular string held by its objects contains a substring
     *
     * @param <T>            The type held by the stream
     * @param stream         The stream to filter
     * @param toMatch        The string to check
     * @param valueExtractor A function to extract the string from the objects contained in the stream
     * @return A (possibly filtered) stream, may be the same as the stream passed in to {@code stream}
     */
    private static <T> Stream<T> contains(
            Stream<T> stream, @Nullable String toMatch, Function<T, String> valueExtractor) {
        if (toMatch != null && !toMatch.isEmpty()) {
            stream =
                    stream.filter(
                            t ->
                                    valueExtractor
                                            .apply(t)
                                            .toLowerCase(Locale.ROOT)
                                            .contains(toMatch));
        }
        return stream;
    }
}
