package data;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


class SimpleDaoTest {

    private static final MapPoint fakePoint = new MapPoint(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null,"") {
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
        List<CulturalContent> culturalList = new ArrayList<CulturalContent>();
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "https://www.newzealand.com/nz/maori-culture/", fakePoint);
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "https://www.newzealand.com/nz/maori-culture/", fakePoint);
        CulturalContent cultural3 = new CulturalContent(2, "/assets/icon.png", "Info2", "https://www.newzealand.com/nz/maori-culture/", fakePoint);

        MapRoute route = new WalkingRoute(1, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", "",20, Difficulty.EASY, 300, 200,  WalkingRoute.RouteType.ONE_WAY);
        MapRoute route2 = new WalkingRoute(2, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", "",20, Difficulty.EASY, 300, 200, WalkingRoute.RouteType.ONE_WAY);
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
        List<CulturalContent> culturalList = new ArrayList<CulturalContent>();
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "https://www.newzealand.com/nz/maori-culture/", fakePoint);
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "https://www.newzealand.com/nz/maori-culture/", fakePoint);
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
        SimpleDao simpleDao = new SimpleDao();
        CulturalContent cultural1 = new CulturalContent(1, "/assets/icon.png", "Info", "https://www.newzealand.com/nz/maori-culture/", fakePoint);
        CulturalContent cultural2 = new CulturalContent(2, "/assets/icon.png", "Info2", "https://www.newzealand.com/nz/maori-culture/", fakePoint);
        MapRoute route = new WalkingRoute(1,"fake","testing purposes only",new Point(-50.604167, 165.973),null,null,"Ruapehu","LINESTRING (0 0)",100,Difficulty.EASY,200,400,WalkingRoute.RouteType.ONE_WAY);
        MapRoute route2 = new WalkingRoute(2, "fake", "testing purposes only", new Point(-50.604167, 165.973), null, null, "Ruapehu", "LINESTRING (0 0)",200, Difficulty.EASY, 300, 200, WalkingRoute.RouteType.ONE_WAY);
        simpleDao.saveCulturalContent(route, cultural1);
        simpleDao.saveCulturalContent(route2, cultural2);
        List<CulturalContent> culturalList1 = simpleDao.getCulturalContent(route);
        List<CulturalContent> culturalList2 = simpleDao.getCulturalContent(route2);
        assertNotEquals(culturalList1, culturalList2);
    }

    @Test
    void noCulturalContentSaved() {
        SimpleDao simpleDao = new SimpleDao();
        List<CulturalContent> culturalList1 = simpleDao.getAllCulturalContent();
        assertTrue(culturalList1.isEmpty());
    }
}