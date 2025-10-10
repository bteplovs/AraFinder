package data.dao;

import static org.junit.jupiter.api.Assertions.*;

import data.dao.builder.HutBuilder;
import data.dao.builder.MapPointBuilder;
import data.filter.HutFilterBuilder;
import data.model.Hut;
import data.model.Point;
import data.repository.DatabaseManager;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

@SuppressWarnings("NullableProblems")
public class HutDaoTest extends MapPointDaoTest<Hut, HutBuilder, HutDao> {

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
                .withDescription(
                        "While its not bookable, turning up unannounced might not be a good idea")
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
    protected MapPointBuilder<Hut> beginFilterA() {
        return dao.create().withFacilities(Set.of("bbq", "fireplace")).withBookable(true);
    }

    @Override
    protected MapPointBuilder<Hut> beginFilterB() {
        return dao.create().withBookable(false);
    }

    @Override
    protected MapPointBuilder<Hut> beginFilterC() {
        return dao.create().withBookable(false).withFacilities(Set.of("pool"));
    }

    @Override
    protected HutFilterBuilder newFilterBuilder() {
        return new HutFilterBuilder();
    }

    @Override
    protected List<FilterTest<Hut>> getFilters() {
        List<FilterTest<Hut>> parent = super.getFilters();
        parent.addAll(
                List.of(
                        new FilterTest<>(
                                "facilities",
                                newFilterBuilder().facilitiesAnyOf(List.of("bbq")),
                                filterA),
                        new FilterTest<>(
                                "multipleFacilities",
                                newFilterBuilder().facilitiesAnyOf(List.of("pool", "fireplace")),
                                filterA,
                                filterC),
                        new FilterTest<>(
                                "facilitiesAndName",
                                newFilterBuilder()
                                        .facilitiesAnyOf(List.of("pool", "fireplace"))
                                        .textQuery("ment"),
                                filterA)));

        return parent;
    }

    @Test
    @Override
    void update() {
        Hut original =
                dao.create()
                        .withFacilities(Set.of("bbq", "fireplace"))
                        .withBookable(true)
                        .withLocation(dissaPOINTment)
                        .withRegion("pacific ocean")
                        .withName("Hut of Disappointment")
                        .withWebpage("https://website.co.nz")
                        .build();

        Hut n =
                dao.update(original)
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
        assertEquals("https://website.co.nz", n.getWebpage());
    }
}
