package data;

import filter.FilterParameters;
import filter.FilterParametersBuilder;
import org.junit.jupiter.api.Test;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


class SimpleDaoTest {

    private static Dao getEmptyDao() {
        return new SimpleDao();
    }

    private static final MapPoint fakePoint = new MapPoint(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null,"") {
        @Override
        public String getMapIcon() {
            return "";
        }
    };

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
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "https://www.newzealand.com/nz/maori-culture/", fakePoint);
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "https://www.newzealand.com/nz/maori-culture/", fakePoint);
        CulturalContent cultural3 = new CulturalContent(2, "/assets/icon.png", "Info2", "https://www.newzealand.com/nz/maori-culture/", fakePoint);

        MapRoute route = new WalkingRoute(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", "",20, Difficulty.EASY, 300, 200,  WalkingRoute.RouteType.ONE_WAY);
        MapRoute route2 = new WalkingRoute(2, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", "",20, Difficulty.EASY, 300, 200, WalkingRoute.RouteType.ONE_WAY);
        Set<String> facilities = new HashSet<>(Set.of("Toilet", "Fire"));
        Hut hut = new Hut(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Canterbury", false, facilities);
        simpleDao.saveCulturalContent(hut, cultural3);
        simpleDao.saveCulturalContent(route, cultural1);
        simpleDao.saveCulturalContent(route2, cultural2);
        culturalList.add(cultural1);
        culturalList.add(cultural2);
        culturalList.add(cultural3);
        List<CulturalContent> culturalListDao = simpleDao.getAllCulturalContent();
        assertTrue(culturalList.containsAll(culturalListDao) && culturalListDao.containsAll(culturalList));
    }

    @Test
    void culturalContentSavedSameRoute() {
        Dao simpleDao = getEmptyDao();
        List<CulturalContent> culturalList = new ArrayList<>();
        MapRoute route = new WalkingRoute(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", "json goes here", 2000, Difficulty.EASY, 300, 200, WalkingRoute.RouteType.ONE_WAY);
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "https://www.newzealand.com/nz/maori-culture/", route);
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "https://www.newzealand.com/nz/maori-culture/", route);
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
        MapRoute route = new WalkingRoute(1,"fake","testing purposes only",new Point(-50.604167, 165.973),null,null,"Ruapehu","LINESTRING (0 0)",100,Difficulty.EASY,200,400,WalkingRoute.RouteType.ONE_WAY);
        MapRoute route2 = new WalkingRoute(2, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", "LINESTRING (0 0)",200, Difficulty.EASY, 300, 200, WalkingRoute.RouteType.ONE_WAY);
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "https://www.newzealand.com/nz/maori-culture/", route);
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "https://www.newzealand.com/nz/maori-culture/", route2);
        simpleDao.saveCulturalContent(route, cultural1);
        simpleDao.saveCulturalContent(route2, cultural2);
        List<CulturalContent> culturalList1 = simpleDao.getCulturalContent(route);
        List<CulturalContent> culturalList2 = simpleDao.getCulturalContent(route2);
        assertNotEquals(culturalList1, culturalList2);
    }

    @Test
    void deleteCulturalContent() {
        Dao simpleDao = getEmptyDao();

        MapRoute route1 = new WalkingRoute(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", "json-here", 300, Difficulty.EASY, 200, 400, WalkingRoute.RouteType.ONE_WAY);
        MapRoute route2 = new WalkingRoute(2, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", "json-here", 300, Difficulty.EASY, 200, 400, WalkingRoute.RouteType.ONE_WAY);
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "https://www.newzealand.com/nz/maori-culture/", route1);
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "https://www.newzealand.com/nz/maori-culture/", route2);

        simpleDao.saveCulturalContent(route1, cultural1);
        simpleDao.saveCulturalContent(route2, cultural2);

        simpleDao.deleteCulturalContent(route2);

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

    private static Campsite testSite(int id, String name) throws MalformedURLException {
        return new Campsite(id, name, name + " is a campsite", new Point(0, 0), "https://example.com",
                URI.create("https://example.com/" + name.replaceAll("\\s+", "_").toLowerCase(Locale.ROOT) + ".png").toURL(),
                name.hashCode() < 0 ? "Nelson" : "Christchurch",
                name.hashCode() % 2 == 0, Set.of(), "that category",
                Set.of("swimming (in rocks)"), Set.of("roller skates"));
    }

    private static Hut testHut(int id, String name) throws MalformedURLException {
        return new Hut(id, name, name + " is a hit hut", new Point(0, 0), "https://example.com/" + name,
                URI.create("https://example.com/" + name.replaceAll("\\s+", "_").toLowerCase(Locale.ROOT) + ".png").toURL(), id % 2 == 0 ? "Auckland" : "Whakatu",
                true, Set.of("bunks"));
    }

    private static WalkingRoute testWalkingRoute(int id, String name, int length_ish) throws MalformedURLException {
        return new WalkingRoute(id, name, name + " is walkable. Or runnable. Probably",
                new Point(Math.sqrt(length_ish), length_ish), "https://example.com/" + name,
                URI.create("https://example.com/" + name.replaceAll("\\s+", "_").toLowerCase(Locale.ROOT) + ".png").toURL(),
                "antarctica", "json-goes-here", length_ish, Difficulty.values()[(length_ish / 1000) % Difficulty.values().length],
                length_ish / 1000, length_ish / 100, WalkingRoute.RouteType.LOOP);
    }

    @Test
    void savingAndRetrievingCampsites() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        Campsite[] expected = {testSite(0, "Rocky Beach"),
                testSite(1, "Tahuna"),
                testSite(2, "Mt Cook"),
                testSite(3, "Ruapehu"),};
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

        Hut[] expected = {testHut(0, "Rocket Mountain"),
                testHut(1, "Dwarf Beach"),
                testHut(2, "Smthn Fishy"),
                testHut(3, "Mt Arthur Hut")};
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

        WalkingRoute[] expected = {testWalkingRoute(0, "Fall track", 7500),
                testWalkingRoute(1, "A nice walk", 13000),
                testWalkingRoute(2, "Round the sand pit a few times", 1000),
                testWalkingRoute(3, "Te Araroa", 3_000_000),
                testWalkingRoute(4, "Puaka James Height Stairs", 4000)};
        List<WalkingRoute> walkingRoutes = List.of(expected).subList(0, 4);
        simpleDao.saveWalkingRoutes(walkingRoutes);
        simpleDao.saveWalkingRoutes(List.of(expected[4]));

        List<WalkingRoute> results = simpleDao.getWalkingRoutes(null);

        for (var walkingRoute : expected) {
            assertTrue(results.contains(walkingRoute), () -> walkingRoute.getName() + " not in results list: " + results);
        }
    }

    @Test
    void updatingCampsite() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        Campsite[] expected = {testSite(0, "Rocky Beach"),
        testSite(1, "Tahuna"),
        testSite(2, "Mt Cook")};

        List<Campsite> campsites = List.of(expected);
        simpleDao.saveCampsites(campsites);

        Campsite replacement = testSite(1, "Tāhuna");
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
        Hut[] expected = {testHut(0, "Rocket Mountain"),
        testHut(1, "Dwarf Beach"),
        testHut(2, "Smthn Fishy")};
        List<Hut> huts = List.of(expected);
        simpleDao.saveHuts(huts);
        Hut replacement = testHut(1, "Elf Beach");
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
        WalkingRoute[] expected = {testWalkingRoute(0, "Fall track", 7500),
        testWalkingRoute(1, "A nice walk", 13000),
        testWalkingRoute(2, "Round the sand pit a few times", 1000)};

        List<WalkingRoute> walkingRoutes = List.of(expected);
        simpleDao.saveWalkingRoutes(walkingRoutes);

        WalkingRoute replacement = testWalkingRoute(1, "Actually its a horrible walk", 13000);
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

        List<Campsite> sites = List.of(testSite(0, "Rocky Beach"), testSite(1, "Tahuna"));
        simpleDao.saveCampsites(sites);

        simpleDao.deleteCampsites(sites);
        List<Campsite> results = simpleDao.getCampsites(null);
        assertEquals(0, results.size());
    }

    @Test
    void deletingHuts() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        Hut[] expected = {testHut(0, "Rocket Mountain"),testHut(1, "Dwarf Beach"),};
        List<Hut> huts = List.of(expected);
        simpleDao.saveHuts(huts);

        simpleDao.deleteHuts(huts);
        List<Hut> results = simpleDao.getHuts(null);
        assertEquals(0, results.size());
    }

    @Test
    void deletingWalkingRoutes() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();
        WalkingRoute[] expected = {testWalkingRoute(0, "Fall track", 7500),
        testWalkingRoute(1, "A nice walk", 13000)};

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
                URI.create("https://example.com/image.png").toURL(), "Top of the South", false, Set.of("toilets", "bbq"), "Standard",
                Set.of("hiking"), Set.of("horse", "4wd"));
        Campsite[] sites = {testSite(0, "Rocket Mountain"), testSite(1, "Tahuna Beach"), testSite(2, "Dwarf Beach")};

        simpleDao.saveCampsites(List.of(target));
        simpleDao.saveCampsites(List.of(sites));

        FilterParameters nameFilter = new FilterParametersBuilder().textQuery("Unique").build();
        FilterParameters activitiesFilter = new FilterParametersBuilder().activitiesAnyOf("hiking").build();
        FilterParameters facilitiesFilter = new FilterParametersBuilder().facilitiesAnyOf("bbq").build();
        FilterParameters regionFilter = new FilterParametersBuilder().regionsAnyOf("top of the south").build();
        FilterParameters[] success = {nameFilter, activitiesFilter, facilitiesFilter, regionFilter};

        for (FilterParameters filterParameters : success) {
            List<Campsite> results = simpleDao.getCampsites(filterParameters);
            assertEquals(List.of(target), results);
        }

        FilterParameters failNameFilter = new FilterParametersBuilder().textQuery("australia").build();
        FilterParameters failActivitiesFilter = new FilterParametersBuilder().activitiesAnyOf("death (mild)").build();
        FilterParameters failFacilitiesFilter = new FilterParametersBuilder().facilitiesAnyOf("shovels").build();
        FilterParameters failRegionFilter = new FilterParametersBuilder().regionsAnyOf("stewart island").build();
        FilterParameters[] fail = {failNameFilter, failActivitiesFilter, failFacilitiesFilter, failRegionFilter};
        for (FilterParameters filterParameters : fail) {
            List<Campsite> results = simpleDao.getCampsites(filterParameters);
            assertEquals(List.of(), results);
        }

        FilterParameters combinedFilters = new FilterParametersBuilder().textQuery("beach").accessByAnyOf("roller skates").build();
        List<Campsite> results = simpleDao.getCampsites(combinedFilters);
        assertEquals(2, results.size());
        assertTrue(results.contains(sites[1]), () -> sites[1].getName() + " not in results list: " + results);
        assertTrue(results.contains(sites[2]), () -> sites[2].getName() + " not in results list: " + results);
    }

    @Test // all filter parameters are tested in one method to prevent too many tests that become unreadable due to creation of test data. (yes this is a bit unreadable itself, but its better)
    void filterHuts() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        Hut target = new Hut(3, "A Unique Name", "Some funny description", new Point(0, 0), "https://example.com/a-unique-page",
                URI.create("https://example.com/image.png").toURL(), "stoke", false, Set.of("toilets", "bbq"));
        Hut[] sites = {testHut(0, "Rocket Mountain"), testHut(1, "Tahuna Hill"), testHut(2, "Dwarf Hill")};

        simpleDao.saveHuts(List.of(target));
        simpleDao.saveHuts(List.of(sites));

        FilterParameters nameFilter = new FilterParametersBuilder().textQuery("Unique").build();
        FilterParameters facilitiesFilter = new FilterParametersBuilder().facilitiesAnyOf("bbq").build();
        FilterParameters regionFilter = new FilterParametersBuilder().regionsAnyOf("stoke").build();
        FilterParameters[] success = {nameFilter, facilitiesFilter, regionFilter};

        for (FilterParameters filterParameters : success) {
            List<Hut> results = simpleDao.getHuts(filterParameters);
            assertEquals(List.of(target), results);
        }

        FilterParameters failNameFilter = new FilterParametersBuilder().textQuery("Australia").build();
        FilterParameters failFacilitiesFilter = new FilterParametersBuilder().facilitiesAnyOf("digging").build();
        FilterParameters failRegionFilter = new FilterParametersBuilder().regionsAnyOf("Stewart Island").build();
        FilterParameters[] fail = {failNameFilter, failFacilitiesFilter, failRegionFilter};
        for (FilterParameters filterParameters : fail) {
            List<Hut> results = simpleDao.getHuts(filterParameters);
            assertEquals(0, results.size());
        }

        FilterParameters combinedFilters = new FilterParametersBuilder().textQuery("hill").facilitiesAnyOf("bunks").build();
        List<Hut> results = simpleDao.getHuts(combinedFilters);
        assertEquals(2, results.size());
        assertTrue(results.contains(sites[1]), () -> sites[1].getName() + " not in results list: " + results);
        assertTrue(results.contains(sites[2]), () -> sites[2].getName() + " not in results list: " + results);
    }

    @Test // all filter parameters are tested in one method to prevent too many tests that become unreadable due to creation of test data. (yes this is a bit unreadable itself, but its better)
    void filterWalkingRoutes() throws MalformedURLException {
        Dao simpleDao = getEmptyDao();

        WalkingRoute target = new WalkingRoute(3, "A Unique Name", "Some funny description", new Point(0, 0), "https://example.com/a-unique-page",
                URI.create("https://example.com/image.png").toURL(), "stoke", "json would go here", 1500, Difficulty.ADVANCED, 20, 60, WalkingRoute.RouteType.RETURN);
        WalkingRoute[] sites = {testWalkingRoute(0, "Rocket Mountain", 10_300), testWalkingRoute(1, "Tahuna Hill", 3000), testWalkingRoute(2, "Dwarf Hill", 1210)};

        simpleDao.saveWalkingRoutes(List.of(target));
        simpleDao.saveWalkingRoutes(List.of(sites));

        FilterParameters nameFilter = new FilterParametersBuilder().textQuery("Unique").build();
        FilterParameters difficulties = new FilterParametersBuilder().difficultiesAnyOf(Difficulty.ADVANCED).build();
        FilterParameters minMaxDistEqFilter = new FilterParametersBuilder().minDistance(1500d).maxDistance(1500d).build();
        FilterParameters minMaxDistZeroMassiveFilter = new FilterParametersBuilder().maxDistance(0d).maxDistance(10_000_000d).build();
        FilterParameters[] success = {nameFilter, difficulties, minMaxDistEqFilter, minMaxDistZeroMassiveFilter};

        for (FilterParameters filterParameters : success) {
            List<WalkingRoute> results = simpleDao.getWalkingRoutes(filterParameters);
            assertTrue(results.contains(target), () -> target.getName() + " not in results list: " + results);
        }

        FilterParameters failNameFilter = new FilterParametersBuilder().textQuery("Australia").build();
        FilterParameters failDifficultyFilter = new FilterParametersBuilder().difficultiesAnyOf(Difficulty.EASY).build();
        FilterParameters failMinJustAbove = new FilterParametersBuilder().minDistance(1501d).build();
        FilterParameters failMaxJustBelow = new FilterParametersBuilder().maxDistance(1499d).build();
        FilterParameters failMinWayAbove = new FilterParametersBuilder().minDistance(1_000_000d).build();
        FilterParameters failMaxZeroBelow = new FilterParametersBuilder().maxDistance(0d).build();
        FilterParameters[] fail = {failNameFilter, failDifficultyFilter, failMinJustAbove, failMaxJustBelow, failMinWayAbove, failMaxZeroBelow};
        for (FilterParameters filterParameters : fail) {
            List<WalkingRoute> results = simpleDao.getWalkingRoutes(filterParameters);
            assertFalse(results.contains(target), () -> target.getName() + " in results list: " + results);
        }

        FilterParameters combinedFilters = new FilterParametersBuilder().textQuery("rocket").minDistance(10_000d).build();
        List<WalkingRoute> results = simpleDao.getWalkingRoutes(combinedFilters);
        assertTrue(results.contains(sites[0]), () -> sites[0].getName() + " not in results list: " + results);
    }
}