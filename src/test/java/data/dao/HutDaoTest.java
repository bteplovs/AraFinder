package data.dao;

import data.dao.builder.HutBuilder;
import data.model.Hut;
import data.model.Point;
import data.repository.DatabaseManager;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class HutDaoTest extends SqlDaoTest<Hut, HutBuilder, HutDao> {

    @Override
    protected void fillDatabase(DatabaseManager database) {}

    @Override
    protected HutDao makeDao(DatabaseManager database) {
        return new HutDao(database);
    }

    @Override
    protected Hut createObjectA() {
        return dao.create()
                .withFacilities(Set.of("bbq", "fireplace"))
                .withBookable(true)
                .withLocation(dissaPOINTment)
                .withRegion("pacific ocean")
                .withName("Hut of Disappointment")
                .build();
    }

    @Override
    protected Hut createObjectB() {
        return dao.create()
                .withBookable(false)
                .withLocation(maraePoint)
                .withWebpage("https://web.site")
                .withName("Te Tiriti O Waitangi Marae")
                .withDescription("While its not bookable, turning up unannounced might not be a good idea")
                .withRegion("Waitangi")
                .build();
    }

    @Override
    protected Hut createObjectI(int i) {
        return dao.create()
                .withBookable(false)
                .withRegion("Moon")
                .withLocation(new Point(50 + i, 60 - i))
                .withName("Hut " + i)
                .withDescription("Note: Requires space suit")
                .withWebpage("https://example.co.nz/hut-" + i + ".html")
                .build();
    }


    @Override
    protected int getId(Hut hut) {
        return hut.getObjectId();
    }


    @Override
    void update() {
        Hut original = dao.create()
                .withFacilities(Set.of("bbq", "fireplace"))
                .withBookable(true)
                .withLocation(dissaPOINTment)
                .withRegion("pacific ocean")
                .withName("Hut of Disappointment")
                .withWebpage("https://website.co.nz")
                .build();

        Hut n = dao.update(original)
                .withFacilities(Set.of())
                .withRegion("mars")
                .withLocation(maraePoint)
                .withName("Space man")
                .build();

        assertEquals(n, dao.getById(original.getObjectId()));

        assertEquals(Set.of(), n.getFacilities());
        assertEquals("mars", n.getRegion());
        assertEquals(maraePoint, n.getLocation());
        assertEquals("Space man", n.getName());
        assertTrue(n.isBookable());
        assertEquals("https://website.co.nz", n.getName());
    }
}
