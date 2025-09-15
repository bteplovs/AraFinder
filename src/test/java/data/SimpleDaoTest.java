package data;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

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
}