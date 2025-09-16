package data;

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

    private static final MapPoint fakePoint = new MapPoint(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null) {
        @Override
        public String getMapIcon() {
            return "";
        }
    };
    @Test
    void tripIdsAreUnique() {
        SimpleDao simpleDao = new SimpleDao();
        Trip a = simpleDao.saveNewTrip("A fun trip", LocalDate.of(2005, 10, 4), LocalDate.ofInstant(Instant.now(), ZoneId.systemDefault()), fakePoint);
        Trip b = simpleDao.saveNewTrip("Another fun trip", LocalDate.of(2010, 10, 4), LocalDate.ofInstant(Instant.now(), ZoneId.systemDefault()), fakePoint);
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    void allCulturalContentReturned() {
        SimpleDao simpleDao = new SimpleDao();
        List<CulturalContent> culturalList = new ArrayList<>();
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "https://www.newzealand.com/nz/maori-culture/", fakePoint);
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "https://www.newzealand.com/nz/maori-culture/", fakePoint);
        CulturalContent cultural3 = new CulturalContent(2, "/assets/icon.png", "Info2", "https://www.newzealand.com/nz/maori-culture/", fakePoint);

        MapRoute route = new WalkingRoute(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", 20, Difficulty.EASY, 300, 200, 400, WalkingRoute.RouteType.ONE_WAY);
        MapRoute route2 = new WalkingRoute(2, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", 20, Difficulty.EASY, 300, 200, 400, WalkingRoute.RouteType.ONE_WAY);
        Set<String> facilities = new HashSet<>(Set.of("Toilet", "Fire"));
        Hut hut = new Hut(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Canterbury", "ChCh", false, facilities);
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
        SimpleDao simpleDao = new SimpleDao();
        List<CulturalContent> culturalList = new ArrayList<>();
        MapRoute route = new WalkingRoute(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", 20, Difficulty.EASY, 300, 200, 400, WalkingRoute.RouteType.ONE_WAY);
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
        SimpleDao simpleDao = new SimpleDao();
        MapRoute route = new WalkingRoute(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", 20, Difficulty.EASY, 300, 200, 400, WalkingRoute.RouteType.ONE_WAY);
        MapRoute route2 = new WalkingRoute(2, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", 20, Difficulty.EASY, 300, 200, 400, WalkingRoute.RouteType.ONE_WAY);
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
        SimpleDao simpleDao = new SimpleDao();

        MapRoute route1 = new WalkingRoute(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", 20, Difficulty.EASY, 300, 200, 400, WalkingRoute.RouteType.ONE_WAY);
        MapRoute route2 = new WalkingRoute(2, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", 20, Difficulty.EASY, 300, 200, 400, WalkingRoute.RouteType.ONE_WAY);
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
        SimpleDao simpleDao = new SimpleDao();
        assertEquals(0, simpleDao.getAllCulturalContent().size());
        assertEquals(0, simpleDao.getCampsites(null).size());
        assertEquals(0, simpleDao.getHuts(null).size());
        assertEquals(0, simpleDao.getWalkingRoutes(null).size());
    }

    private static Campsite testSite(int id, String name) throws MalformedURLException {
        return new Campsite(id, name, name + " is a campsite", new Point(0, 0), "https://example.com",
                URI.create("https://example.com/" + name.replaceAll("\\s+", "_").toLowerCase(Locale.ROOT) + ".png").toURL(),
                "that place", name.hashCode() < 0 ? "Nelson" : "Christchurch",
                name.hashCode() % 2 == 0, Set.of(), "that category",
                Set.of("swimming (in rocks)"), Set.of("horse", "roller skates"));
    }

    private static Hut testHut(int id, String name) throws MalformedURLException {
        return new Hut(id, name, name + " is a hit hut", new Point(0, 0), "https://example.com/" + name,
                URI.create("https://example.com/" + name.replaceAll("\\s+", "_").toLowerCase(Locale.ROOT) + ".png").toURL(), id % 2 == 0 ? "Auckland" : "Whakatu",
                "this place", true, Set.of("toilets", "bunks"));
    }

    private static WalkingRoute testWalkingRoute(int id, String name, int length_ish) throws MalformedURLException {
        return new WalkingRoute(id, name, name + " is walkable. Or runnable. Probably",
                new Point(Math.sqrt(length_ish), length_ish), "https://example.com/" + name,
                URI.create("https://example.com/" + name.replaceAll("\\s+", "_").toLowerCase(Locale.ROOT) + ".png").toURL(),
                "json-goes-here", length_ish, Difficulty.values()[(length_ish / 1000) % Difficulty.values().length],
                length_ish / 100, length_ish / 1000, length_ish / 100, WalkingRoute.RouteType.LOOP);
    }

    @Test
    void savingAndRetrievingCampsites() throws MalformedURLException {
        SimpleDao simpleDao = new SimpleDao();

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
        SimpleDao simpleDao = new SimpleDao();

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
        SimpleDao simpleDao = new SimpleDao();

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
        SimpleDao simpleDao = new SimpleDao();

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
        SimpleDao simpleDao = new SimpleDao();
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
        SimpleDao simpleDao = new SimpleDao();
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
        SimpleDao simpleDao = new SimpleDao();

        List<Campsite> sites = List.of(testSite(0, "Rocky Beach"), testSite(1, "Tahuna"));
        simpleDao.saveCampsites(sites);

        simpleDao.deleteCampsites(sites);
        List<Campsite> results = simpleDao.getCampsites(null);
        assertEquals(0, results.size());
    }

    @Test
    void deletingHuts() throws MalformedURLException {
        SimpleDao simpleDao = new SimpleDao();

        Hut[] expected = {testHut(0, "Rocket Mountain"),testHut(1, "Dwarf Beach"),};
        List<Hut> huts = List.of(expected);
        simpleDao.saveHuts(huts);

        simpleDao.deleteHuts(huts);
        List<Hut> results = simpleDao.getHuts(null);
        assertEquals(0, results.size());
    }

    @Test
    void deletingWalkingRoutes() throws MalformedURLException {
        SimpleDao simpleDao = new SimpleDao();
        WalkingRoute[] expected = {testWalkingRoute(0, "Fall track", 7500),
        testWalkingRoute(1, "A nice walk", 13000)};

        List<WalkingRoute> walkingRoutes = List.of(expected);
        simpleDao.saveWalkingRoutes(walkingRoutes);

        simpleDao.deleteWalkingRoutes(walkingRoutes);
        List<WalkingRoute> results = simpleDao.getWalkingRoutes(null);
        assertEquals(0, results.size());
    }
}