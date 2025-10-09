package data;

import static org.junit.jupiter.api.Assertions.*;

import data.model.Campsite;
import data.model.CulturalContent;
import data.model.Difficulty;
import data.model.Hut;
import data.model.MapPoint;
import data.model.MapRoute;
import data.model.Point;
import data.model.Trip;
import data.model.WalkingRoute;
import filter.FilterParameters;
import filter.FilterParametersBuilder;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.Test;

// spotless:off
@SuppressWarnings("deprecation") // this is a test for a deprecated class, of course it will use deprecated methods...
abstract class DaoTest {

    protected abstract Dao getEmptyDao();

    protected static final MapPoint fakePoint = new WalkingRoute(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null,"", null, 1200, null, 20, 50, WalkingRoute.RouteType.LOOP);

    @Test
    void tripIdsAreUnique() {
        Dao simpleDao = getEmptyDao();
        Trip a = simpleDao.saveNewTrip("A fun trip", LocalDate.of(2005, 10, 4), LocalDate.ofInstant(Instant.now(), ZoneId.systemDefault()), fakePoint);
        Trip b = simpleDao.saveNewTrip("Another fun trip", LocalDate.of(2010, 10, 4), LocalDate.ofInstant(Instant.now(), ZoneId.systemDefault()), fakePoint);
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    void allCulturalContentReturned() {
        Dao simpleDao = getEmptyDao();
        List<CulturalContent> culturalList = new ArrayList<>();
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "Kia-ora","https://www.newzealand.com/nz/maori-culture/abc");
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "Kia-ora","https://www.newzealand.com/nz/maori-culture/def");
        CulturalContent cultural3 = new CulturalContent(3, "/assets/icon.png", "Info3", "Kia-ora","https://www.newzealand.com/nz/maori-culture/qez");

        MapRoute route = new WalkingRoute(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", "",20, Difficulty.EASY, 300, 200,  WalkingRoute.RouteType.ONE_WAY);
        MapRoute route2 = new WalkingRoute(2, "fake 2 electric boogaloo", "testing purposes only", new Point(-52.604167, 166.973), null, null, "Ruapehu", "",20, Difficulty.EASY, 300, 200, WalkingRoute.RouteType.ONE_WAY);
        Set<String> facilities = new HashSet<>(Set.of("Toilet", "Fire"));
        Hut hut = new Hut(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Canterbury", false, facilities);
        simpleDao.saveCulturalContent(hut, cultural3);
        simpleDao.saveCulturalContent(route, cultural1);
        simpleDao.saveCulturalContent(route2, cultural2);
        culturalList.add(cultural1);
        culturalList.add(cultural2);
        culturalList.add(cultural3);
        List<CulturalContent> culturalListDao = simpleDao.getAllCulturalContent();
        var cmp = Comparator.comparingInt(CulturalContent::getId);
        assertEquals(culturalList.stream().sorted(cmp).toList(), culturalListDao.stream().sorted(cmp).toList());
    }

    @Test
    void culturalContentSavedSameRoute() {
        Dao simpleDao = getEmptyDao();
        List<CulturalContent> culturalList = new ArrayList<>();
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "Kia-ora","https://www.newzealand.com/nz/maori-culture/abcd");
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "Kia-ora", "https://www.newzealand.com/nz/maori-culture/xyz");
        MapRoute route = new WalkingRoute(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", "", 100,Difficulty.EASY, 300, 200, WalkingRoute.RouteType.ONE_WAY);
        simpleDao.saveCulturalContent(route, cultural1);
        simpleDao.saveCulturalContent(route, cultural2);
        culturalList.add(cultural1);
        culturalList.add(cultural2);
        List<CulturalContent> culturalListDao = simpleDao.getCulturalContent(route);
        assertEquals(culturalList, culturalListDao);
    }

    @Test
    void culturalContentSavedDifferentRoute() {
        Dao simpleDao = getEmptyDao();
        MapRoute route = new WalkingRoute(1,"this ones real! wait no","testing purposes only",new Point(-49.604167, 165.973),null,null,"Ruapehu","LINESTRING (0 0)",100,Difficulty.EASY,200,400,WalkingRoute.RouteType.ONE_WAY);
        MapRoute route2 = new WalkingRoute(2, "still fake", "still testing", new Point(-50.604167, 135.973), null, null, "Ruapehu", "LINESTRING (0 0)",200, Difficulty.EASY, 300, 200, WalkingRoute.RouteType.ONE_WAY);
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "Kia-ora", "https://www.newzealand.com/nz/maori-culture/");
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "Kia-ora", "https://www.newzealand.com/nz/maori-culture/");
        simpleDao.saveCulturalContent(route, cultural1);
        simpleDao.saveCulturalContent(route2, cultural2);
        List<CulturalContent> culturalList1 = simpleDao.getCulturalContent(route);
        List<CulturalContent> culturalList2 = simpleDao.getCulturalContent(route2);
        assertNotEquals(culturalList1, culturalList2);
    }

    @Test
    void deleteCulturalContent() {
        Dao simpleDao = getEmptyDao();

        MapRoute route1 = new WalkingRoute(1, "this is fake", "testing purposes only", new Point(-36.604167, 65.973), null, null, "Middle of the indian ocean", "json-here", 300, Difficulty.EASY, 200, 400, WalkingRoute.RouteType.ONE_WAY);
        MapRoute route2 = new WalkingRoute(2, "you guessed it, fake", "still writing my tests", new Point(-20.604167, 163.973), null, null, "Ruapehu", "json-here", 300, Difficulty.EASY, 200, 400, WalkingRoute.RouteType.ONE_WAY);
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "Kia-ora","https://www.newzealand.com/nz/maori-culture/look-ma-im-a-url");
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "Kia-ora","https://www.newzealand.com/nz/maori-culture/i-was-crazy-once-they-locked-me-in-a-room-a-room-with-seng");

        simpleDao.saveCulturalContent(route1, cultural1);
        simpleDao.saveCulturalContent(route2, cultural2);

        simpleDao.deleteCulturalContent(cultural2);

        List<CulturalContent> results = simpleDao.getAllCulturalContent();
        assertEquals(1, results.size());
        assertTrue(results.contains(cultural1));
    }

    @Test
    void startsEmpty() {
        Dao simpleDao = getEmptyDao();
        assertEquals(0, simpleDao.getAllCulturalContent().size());
        assertEquals(0, simpleDao.getCampsites(null).size());
        assertEquals(0, simpleDao.getHuts(null).size());
        assertEquals(0, simpleDao.getWalkingRoutes(null).size());
    }

    private static int siteCounter = 0;
    private static Campsite testSite(String name) throws MalformedURLException {
        int id = siteCounter++;
        return new Campsite(id, name, name + " is a campsite", new Point(id % 55, (30 + id) % 60), "https://example.com/" + name,
                URI.create("https://example.com/" + name.replaceAll("\\s+", "_").toLowerCase(Locale.ROOT) + ".png").toURL(),
                name.hashCode() < 0 ? "Nelson" : "Christchurch",
                name.hashCode() % 2 == 0, Set.of(), "that category",
                Set.of("swimming (in rocks)"), Set.of("roller skates"));
    }

    private static int hutCounter = 0;
    private static Hut testHut(String name) throws MalformedURLException {
        int id = hutCounter++;
        return new Hut(id, name, name + " is a hit hut", new Point(id % 50, id % 60), "https://example.com/" + name,
                URI.create("https://example.com/" + name.replaceAll("\\s+", "_").toLowerCase(Locale.ROOT) + ".png").toURL(), id % 2 == 0 ? "Auckland" : "Whakatu",
                true, Set.of("bunks"));
    }

    private static int routeCounter = 0;
    private static WalkingRoute testWalkingRoute(String name, int length_ish) throws MalformedURLException {
        int id = routeCounter++;
        return new WalkingRoute(id, name, name + " is walkable. Or runnable. Probably",
                new Point(Math.sqrt(length_ish), length_ish), "https://example.com/" + name,
                URI.create("https://example.com/" + name.replaceAll("\\s+", "_").toLowerCase(Locale.ROOT) + ".png").toURL(),
                "antarctica", "json-goes-here", length_ish, Difficulty.values()[(length_ish / 1000) % Difficulty.values().length],
                length_ish / 1000, length_ish / 100, WalkingRoute.RouteType.LOOP);
    }

    @Test
    void savingAndRetrievingCampsites() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        Campsite[] expected = {testSite("Rocky Beach"),
                testSite("Tahuna"),
                testSite("Mt Cook"),
                testSite("Ruapehu"),};
        simpleDao.saveCampsites(List.of(expected).subList(0, 3));
        simpleDao.saveCampsites(List.of(expected[3]));

        List<Campsite> results = simpleDao.getCampsites(null);
        for (var campsite : expected) {
            assertTrue(results.contains(campsite), () -> campsite.getName() + " not in results list: " + results);
        }
    }

    @Test
    void savingAndRetrievingHuts() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        Hut[] expected = {testHut("Rocket Mountain"),
                testHut("Dwarf Beach"),
                testHut("Smthn Fishy"),
                testHut("Mt Arthur Hut")};
        List<Hut> huts = List.of(expected).subList(0, 3);
        simpleDao.saveHuts(huts);
        simpleDao.saveHuts(List.of(expected[3]));

        List<Hut> results = simpleDao.getHuts(null);
        for (var hut : expected) {
            assertTrue(results.contains(hut), () -> hut.getName() + " not in results list: " + results);
        }
    }

    @Test
    void savingAndRetrievingWalkingRoutes() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        WalkingRoute[] expected = {testWalkingRoute("Fall track", 7500),
                testWalkingRoute("A nice walk", 13000),
                testWalkingRoute("Round the sand pit a few times", 1000),
                testWalkingRoute("Te Araroa", 3_000_000),
                testWalkingRoute("Puaka James Height Stairs", 4000)};
        List<WalkingRoute> walkingRoutes = List.of(expected).subList(0, 4);
        simpleDao.saveWalkingRoutes(walkingRoutes);
        simpleDao.saveWalkingRoutes(List.of(expected[4]));

        List<WalkingRoute> results = simpleDao.getWalkingRoutes(null);

        // unroll loop for easier debugging
        assertTrue(results.contains(expected[0]), () -> expected[0].getName() + " not in results list: " + results);
        assertTrue(results.contains(expected[1]), () -> expected[1].getName() + " not in results list: " + results);
        assertTrue(results.contains(expected[2]), () -> expected[2].getName() + " not in results list: " + results);
        assertTrue(results.contains(expected[3]), () -> expected[3].getName() + " not in results list: " + results);
        assertTrue(results.contains(expected[4]), () -> expected[4].getName() + " not in results list: " + results);
    }

    @Test
    void updatingCampsite() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        int id = siteCounter++;
        Campsite[] expected = {testSite("Rocky Beach"),
                new Campsite(id, "Tahuna", "Tahuna" + " is a campsite", new Point(id % 45, (20 + id) % 60), "https://example.com/Tahuna",
                        URI.create("https://example.com/tahuna.png").toURL(),
                        "Nelson",
                        true, Set.of(), "that category",
                        Set.of("swimming (in rocks)"), Set.of("roller skates")),
        testSite("Mt Cook")};

        List<Campsite> campsites = List.of(expected);
        simpleDao.saveCampsites(campsites);

        Campsite replacement = new Campsite(id, "Tahuna", "Tahuna" + " is a campsite", new Point(id % 55, (30 + id) % 32), "https://example.com/Tahuna",
                URI.create("https://example.com/tahuna.png").toURL(),
                "Nelson",
                false, Set.of(), "that category",
                Set.of("swimming (in rocks)"), Set.of("roller skates"));
        expected[1] = replacement;
        simpleDao.saveCampsites(List.of(replacement));

        List<Campsite> results = simpleDao.getCampsites(null);
        for (var campsite : expected) {
            assertTrue(results.contains(campsite), () -> campsite.getName() + " not in results list: " + results);
        }
    }

    @Test
    void updatingHut() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();
        Hut[] expected = {testHut("Rocket Mountain"),
        testHut("Dwarf Beach"),
        testHut("Smthn Fishy")};
        List<Hut> huts = List.of(expected);
        simpleDao.saveHuts(huts);
        Hut replacement = testHut("Elf Beach");
        expected[1] = replacement;
        simpleDao.saveHuts(List.of(replacement));
        List<Hut> results = simpleDao.getHuts(null);
        for (var hut : expected) {
            assertTrue(results.contains(hut), () -> hut.getName() + " not in results list: " + results);
        }
    }

    @Test
    void updatingWalkingRoute() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();
        WalkingRoute[] expected = {testWalkingRoute("Fall track", 7500),
        testWalkingRoute("A nice walk", 13000),
        testWalkingRoute("Round the sand pit a few times", 1000)};

        List<WalkingRoute> walkingRoutes = List.of(expected);
        simpleDao.saveWalkingRoutes(walkingRoutes);

        WalkingRoute replacement = testWalkingRoute("Actually its a horrible walk", 13000);
        expected[1] = replacement;
        simpleDao.saveWalkingRoutes(List.of(replacement));

        List<WalkingRoute> results = simpleDao.getWalkingRoutes(null);
        for (var walkingRoute : expected) {
            assertTrue(results.contains(walkingRoute), () -> walkingRoute.getName() + " not in results list: " + results);
        }
    }

    @Test
    void deletingCampsites() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        List<Campsite> sites = List.of(testSite("Rocky Beach"), testSite("Tahuna"));
        simpleDao.saveCampsites(sites);

        simpleDao.deleteCampsites(sites);
        List<Campsite> results = simpleDao.getCampsites(null);
        assertEquals(0, results.size());
    }

    @Test
    void deletingHuts() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        Hut[] expected = {testHut("Rocket Mountain"),testHut("Dwarf Beach"),};
        List<Hut> huts = List.of(expected);
        simpleDao.saveHuts(huts);

        simpleDao.deleteHuts(huts);
        List<Hut> results = simpleDao.getHuts(null);
        assertEquals(0, results.size());
    }

    @Test
    void deletingWalkingRoutes() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();
        WalkingRoute[] expected = {testWalkingRoute("Fall track", 7500),
        testWalkingRoute("A nice walk", 13000)};

        List<WalkingRoute> walkingRoutes = List.of(expected);
        simpleDao.saveWalkingRoutes(walkingRoutes);

        simpleDao.deleteWalkingRoutes(walkingRoutes);
        List<WalkingRoute> results = simpleDao.getWalkingRoutes(null);
        assertEquals(0, results.size());
    }

    @Test // all filter parameters are tested in one method to prevent too many tests that become unreadable due to creation of test data. (yes this is a bit unreadable itself, but its better)
    void filterCampsites() throws MalformedURLException {
            Dao simpleDao = getEmptyDao();

        Campsite target = new Campsite(3, "A Unique Name", "Some funny description", new Point(0, 0), "https://example.com/a-unique-page",
                URI.create("https://example.com/image.png").toURL(), "top of the south", false, Set.of("toilets", "bbq"), "Standard",
                Set.of("hiking"), Set.of("horse", "4wd"));
        Campsite[] sites = {testSite("Rocket Mountain"), testSite("Tahuna Beach"), testSite("Dwarf Beach")};

        simpleDao.saveCampsites(List.of(target));
        simpleDao.saveCampsites(List.of(sites));

        FilterParameters nameFilter = new FilterParametersBuilder().textQuery("Unique").build();
        FilterParameters activitiesFilter = new FilterParametersBuilder().activitiesAnyOf("hiking").build();
        FilterParameters facilitiesFilter = new FilterParametersBuilder().facilitiesAnyOf("bbq").build();
        FilterParameters regionFilter = new FilterParametersBuilder().regionsAnyOf("top of the south").build();

        // not a loop to provide better errors
        assertEquals(List.of(target), simpleDao.getCampsites(nameFilter));
        assertEquals(List.of(target), simpleDao.getCampsites(activitiesFilter));
        assertEquals(List.of(target), simpleDao.getCampsites(facilitiesFilter));
        assertEquals(List.of(target), simpleDao.getCampsites(regionFilter));

        FilterParameters failNameFilter = new FilterParametersBuilder().textQuery("australia").build();
        FilterParameters failActivitiesFilter = new FilterParametersBuilder().activitiesAnyOf("death (mild)").build();
        FilterParameters failFacilitiesFilter = new FilterParametersBuilder().facilitiesAnyOf("shovels").build();
        FilterParameters failRegionFilter = new FilterParametersBuilder().regionsAnyOf("stewart island").build();

        // not a loop to provide better errors
        assertEquals(List.of(), simpleDao.getCampsites(failNameFilter));
        assertEquals(List.of(), simpleDao.getCampsites(failActivitiesFilter));
        assertEquals(List.of(), simpleDao.getCampsites(failFacilitiesFilter));
        assertEquals(List.of(), simpleDao.getCampsites(failRegionFilter));

        FilterParameters combinedFilters = new FilterParametersBuilder().textQuery("beach").accessByAnyOf("roller skates").build();
        List<Campsite> results = simpleDao.getCampsites(combinedFilters);
        assertEquals(2, results.size());
        assertTrue(results.contains(sites[1]), () -> sites[1].getName() + " not in results list: " + results);
        assertTrue(results.contains(sites[2]), () -> sites[2].getName() + " not in results list: " + results);
    }

    @Test // all filter parameters are tested in one method to prevent too many tests that become unreadable due to creation of test data. (yes this is a bit unreadable itself, but its better)
    void filterHuts() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        Hut target = new Hut(hutCounter++, "A Unique Name", "Some funny description", new Point(0, 0), "https://example.com/a-unique-page",
                URI.create("https://example.com/unique_image.png").toURL(), "stoke", false, Set.of("toilets", "bbq"));
        Hut[] sites = {testHut("Rocket Mountain"), testHut("Tahuna Hill"), testHut("Dwarf Hill")};

        simpleDao.saveHuts(List.of(target));
        simpleDao.saveHuts(List.of(sites));

        FilterParameters nameFilter = new FilterParametersBuilder().textQuery("Unique").build();
        FilterParameters facilitiesFilter = new FilterParametersBuilder().facilitiesAnyOf("bbq").build();
        FilterParameters regionFilter = new FilterParametersBuilder().regionsAnyOf("stoke").build();

        // not a loop to provide better errors
        assertEquals(List.of(target), simpleDao.getHuts(nameFilter));
        assertEquals(List.of(target), simpleDao.getHuts(facilitiesFilter));
        assertEquals(List.of(target), simpleDao.getHuts(regionFilter));

        FilterParameters failNameFilter = new FilterParametersBuilder().textQuery("Australia").build();
        FilterParameters failFacilitiesFilter = new FilterParametersBuilder().facilitiesAnyOf("digging").build();
        FilterParameters failRegionFilter = new FilterParametersBuilder().regionsAnyOf("Stewart Island").build();

        // not a loop to provide better errors
        assertEquals(0, simpleDao.getHuts(failNameFilter).size());
        assertEquals(0, simpleDao.getHuts(failFacilitiesFilter).size());
        assertEquals(0, simpleDao.getHuts(failRegionFilter).size());

        FilterParameters combinedFilters = new FilterParametersBuilder().textQuery("hill").facilitiesAnyOf("bunks").build();
        List<Hut> results = simpleDao.getHuts(combinedFilters);
        assertEquals(2, results.size());
        assertTrue(results.contains(sites[1]), () -> sites[1].getName() + " not in results list: " + results);
        assertTrue(results.contains(sites[2]), () -> sites[2].getName() + " not in results list: " + results);
    }

    @Test // all filter parameters are tested in one method to prevent too many tests that become unreadable due to creation of test data. (yes this is a bit unreadable itself, but its better)
    void filterWalkingRoutes() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        WalkingRoute target = new WalkingRoute(routeCounter++, "A Unique Name", "Some funny description", new Point(0, 0), "https://example.com/a-unique-page",
                URI.create("https://example.com/image.png").toURL(), "stoke", "json would go here", 1500, Difficulty.ADVANCED, 20, 60, WalkingRoute.RouteType.RETURN);
        WalkingRoute[] sites = {testWalkingRoute("Rocket Mountain", 10_300), testWalkingRoute("Tahuna Hill", 3000), testWalkingRoute("Dwarf Hill", 1210)};

        simpleDao.saveWalkingRoutes(List.of(target));
        simpleDao.saveWalkingRoutes(List.of(sites));

        FilterParameters nameFilter = new FilterParametersBuilder().textQuery("Unique").build();
        FilterParameters difficulties = new FilterParametersBuilder().difficultiesAnyOf(Difficulty.ADVANCED).build();
        FilterParameters minMaxDistEqFilter = new FilterParametersBuilder().minDistance(1500d).maxDistance(1500d).build();
        FilterParameters minMaxDistZeroMassiveFilter = new FilterParametersBuilder().maxDistance(0d).maxDistance(10_000_000d).build();

        // not a loop to provide better error messages
        List<WalkingRoute> nameResults = simpleDao.getWalkingRoutes(nameFilter);
        assertTrue(nameResults.contains(target), () -> target.getName() + " not in nameResults list: " + nameResults);
        List<WalkingRoute> difficultyResults = simpleDao.getWalkingRoutes(difficulties);
        assertTrue(difficultyResults.contains(target), () -> target.getName() + " not in difficultyResults list: " + difficultyResults);
        List<WalkingRoute> minMaxResults = simpleDao.getWalkingRoutes(minMaxDistEqFilter);
        assertTrue(minMaxResults.contains(target), () -> target.getName() + " not in minMaxResults list: " + minMaxResults);
        List<WalkingRoute> minMaxZeroResults = simpleDao.getWalkingRoutes(minMaxDistZeroMassiveFilter);
        assertTrue(minMaxZeroResults.contains(target), () -> target.getName() + " not in minMaxZeroResults list: " + minMaxZeroResults);

        FilterParameters failNameFilter = new FilterParametersBuilder().textQuery("Australia").build();
        FilterParameters failDifficultyFilter = new FilterParametersBuilder().difficultiesAnyOf(Difficulty.EASY).build();
        FilterParameters failMinJustAbove = new FilterParametersBuilder().minDistance(1501d).build();
        FilterParameters failMaxJustBelow = new FilterParametersBuilder().maxDistance(1499d).build();
        FilterParameters failMinWayAbove = new FilterParametersBuilder().minDistance(1_000_000d).build();
        FilterParameters failMaxZeroBelow = new FilterParametersBuilder().maxDistance(0d).build();
        // not a loop to provide better error messages
        List<WalkingRoute> failNameResults = simpleDao.getWalkingRoutes(failNameFilter);
        assertFalse(failNameResults.contains(target), () -> target.getName() + " in failNameResults list: " + failNameResults);
        List<WalkingRoute> failDifficultyResults = simpleDao.getWalkingRoutes(failDifficultyFilter);
        assertFalse(failDifficultyResults.contains(target), () -> target.getName() + " in failDifficultyResults list: " + failDifficultyResults);
        List<WalkingRoute> failMinJustResults = simpleDao.getWalkingRoutes(failMinJustAbove);
        assertFalse(failMinJustResults.contains(target), () -> target.getName() + " in failMinJustResults list: " + failMinJustResults);
        List<WalkingRoute> failMaxJustResults = simpleDao.getWalkingRoutes(failMaxJustBelow);
        assertFalse(failMaxJustResults.contains(target), () -> target.getName() + " in failMaxJustResults list: " + failMaxJustResults);
        List<WalkingRoute> failMinWayResults = simpleDao.getWalkingRoutes(failMinWayAbove);
        assertFalse(failMinWayResults.contains(target), () -> target.getName() + " in failMinWayResults list: " + failMinWayResults);
        List<WalkingRoute> failMaxZeroResults = simpleDao.getWalkingRoutes(failMaxZeroBelow);
        assertFalse(failMaxZeroResults.contains(target), () -> target.getName() + " in failMaxZeroResults list: " + failMaxZeroResults);

        FilterParameters combinedFilters = new FilterParametersBuilder().textQuery("rocket").minDistance(10_000d).build();
        List<WalkingRoute> results = simpleDao.getWalkingRoutes(combinedFilters);
        assertTrue(results.contains(sites[0]), () -> sites[0].getName() + " not in results list: " + results);
    }
}
// spotless:on
