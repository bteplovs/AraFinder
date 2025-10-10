package data.dao;

import static org.junit.jupiter.api.Assertions.*;

import data.dao.builder.CampsiteBuilder;
import data.dao.builder.MapPointBuilder;
import data.filter.CampsiteFilterBuilder;
import data.model.Campsite;
import data.model.Point;
import data.repository.DatabaseManager;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

@SuppressWarnings("NullableProblems")
public class CampsiteDaoTest extends MapPointDaoTest<Campsite, CampsiteBuilder, CampsiteDao> {
    @Override
    protected void fillDatabase(DatabaseManager database) {}

    @Override
    protected CampsiteDao makeDao(DatabaseManager database) {
        return new CampsiteDao(database);
    }

    @Override
    protected Campsite createObjectA() {
        return dao.create()
                .withBookable(false)
                .withAccessibleVehicles(Set.of("horse"))
                .withActivities(Set.of())
                .withCategory("beach")
                .withLocation(maraePoint)
                .withName("Sandy Horse Beach")
                .withRegion("Tahunanui")
                .withDescription("(not a good password)")
                .build();
    }

    @Override
    protected Campsite createObjectB() {
        return dao.create()
                .withBookable(true)
                .withActivities(Set.of("snorkelling", "sandcastles"))
                .withRegion("Taupō")
                .withName("Sandy Lake Shore")
                .withLocation(dissaPOINTment)
                .build();
    }

    @Override
    protected Campsite createObjectI(int i) {
        return dao.create()
                .withBookable(true)
                .withRegion("tahuna")
                .withLocation(new Point(70 - i, 10 + i))
                .withName("Some Point " + i)
                .withDescription("idkenatp")
                .build();
    }

    @Test
    @Override
    void update() {
        Campsite original =
                dao.create()
                        .withBookable(false)
                        .withAccessibleVehicles(Set.of("horse"))
                        .withActivities(Set.of())
                        .withCategory("beach")
                        .withLocation(maraePoint)
                        .withName("Sandy Horse Beach")
                        .withRegion("Tahunanui")
                        .withDescription("(not a good password)")
                        .build();

        Campsite n =
                dao.update(original)
                        .withActivities(Set.of("splashing"))
                        .withAccessibleVehicles(Set.of("horse", "car"))
                        .withDescription("Yayy!")
                        .withRegion("Kaiteriteri")
                        .build();

        assertEquals(n, dao.getById(original.getObjectId()));

        assertFalse(n.isBookable());
        assertEquals(Set.of("splashing"), n.getActivities());
        assertEquals(Set.of("horse", "car"), n.getAccessibleVehicles());
        assertEquals("beach", n.getCategory());
        assertEquals("Sandy Horse Beach", n.getName());
        assertEquals("Kaiteriteri", n.getRegion());
        assertEquals("Yayy!", n.getDescription());
        assertEquals(maraePoint, n.getLocation());
    }

    @Override
    protected MapPointBuilder<Campsite> beginFilterA() {
        return dao.create()
                .withBookable(false)
                .withAccessibleVehicles(Set.of("horse"))
                .withActivities(Set.of("sandcastles"))
                .withCategory("beach")
                .withFacilities(Set.of("toilets - flush", "showers", "horse showers"));
    }

    @Override
    protected MapPointBuilder<Campsite> beginFilterB() {
        return dao.create()
                .withBookable(true)
                .withActivities(Set.of("snorkelling", "sandcastles"))
                .withFacilities(Set.of("toilets - flush", "showers"));
    }

    @Override
    protected MapPointBuilder<Campsite> beginFilterC() {
        return dao.create()
                .withBookable(true)
                .withAccessibleVehicles(Set.of("horse", "4wd"))
                .withActivities(Set.of("snorkelling"))
                .withFacilities(Set.of("showers"));
    }

    @Override
    protected CampsiteFilterBuilder newFilterBuilder() {
        return new CampsiteFilterBuilder();
    }

    @Override
    protected List<FilterTest<Campsite>> getFilters() {
        List<FilterTest<Campsite>> base = super.getFilters();
        base.addAll(
                List.of(
                        new FilterTest<>(
                                "accessibleVehicles",
                                newFilterBuilder().accessByAnyOf(List.of("horse")),
                                filterA,
                                filterC),
                        new FilterTest<>(
                                "accessibleVehicles2",
                                newFilterBuilder().accessByAnyOf(List.of("horse", "4wd")),
                                filterA,
                                filterC),
                        new FilterTest<>(
                                "accessibleVehicles3",
                                newFilterBuilder().accessByAnyOf(List.of("4wd")),
                                filterC),
                        new FilterTest<>(
                                "activities",
                                newFilterBuilder().activitiesAnyOf(List.of("snorkelling")),
                                filterB,
                                filterC),
                        new FilterTest<>(
                                "multipleActivities",
                                newFilterBuilder()
                                        .activitiesAnyOf(List.of("sandcastles", "snorkelling")),
                                filterA,
                                filterB,
                                filterC),
                        new FilterTest<>(
                                "activitiesAndVehicles",
                                newFilterBuilder()
                                        .activitiesAnyOf(List.of("sandcastles"))
                                        .accessByAnyOf(List.of("horse")),
                                filterA),
                        new FilterTest<>(
                                "facilities",
                                newFilterBuilder().facilitiesAnyOf(List.of("horse showers")),
                                filterA),
                        new FilterTest<>(
                                "multipleFacilities",
                                newFilterBuilder()
                                        .facilitiesAnyOf(List.of("showers", "toilets - flush")),
                                filterA,
                                filterB,
                                filterC),
                        new FilterTest<>(
                                "activitiesFacilitiesVehicles",
                                newFilterBuilder()
                                        .facilitiesAnyOf(List.of("showers"))
                                        .accessByAnyOf(List.of("horse"))
                                        .activitiesAnyOf(List.of("sandcastles")),
                                filterA),
                        new FilterTest<>(
                                "regionAndVehicle",
                                newFilterBuilder().accessByAnyOf(Set.of("horse")).textQuery("moon"),
                                filterC)));
        return base;
    }
}
