package data.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import data.dao.builder.MapPointBuilder;
import data.dao.builder.WalkingRouteBuilder;
import data.filter.WalkingRouteFilterBuilder;
import data.model.Difficulty;
import data.model.Point;
import data.model.WalkingRoute;
import data.repository.DatabaseManager;
import org.junit.jupiter.api.Test;

import java.util.List;

@SuppressWarnings("NullableProblems")
public class WalkingRouteDaoTest
        extends MapPointDaoTest<WalkingRoute, WalkingRouteBuilder, WalkingRouteDao> {
    @Override
    protected WalkingRouteFilterBuilder newFilterBuilder() {
        return new WalkingRouteFilterBuilder();
    }

    @Override
    protected void fillDatabase(DatabaseManager database) {}

    @Override
    protected WalkingRouteDao makeDao(DatabaseManager database) {
        return new WalkingRouteDao(database);
    }

    @Override
    protected WalkingRoute createObjectA() {
        return dao.create()
                .length(500)
                .routeType(WalkingRoute.RouteType.LOOP)
                .minTime(50)
                .maxTime(70)
                .difficulty(Difficulty.EASY)
                .withRegion("canterbury")
                .withLocation(maraePoint)
                .withName("Awesome Circuit")
                .withDescription("Loop de loop de loop de loop de loop")
                .build();
    }

    @Override
    protected WalkingRoute createObjectB() {
        return dao.create()
                .length(20)
                .minTime(1)
                .difficulty(Difficulty.EASIEST)
                .maxTime(2)
                .withRegion("antarctica")
                .withLocation(dissaPOINTment)
                .withName("Brrrrrrrr")
                .withDescription("keep running or you might freeze")
                .build();
    }

    @Override
    protected WalkingRoute createObjectI(int i) {
        return dao.create()
                .length(i * 750)
                .minTime(10 * i)
                .maxTime(20 * i)
                .difficulty(Difficulty.values()[i % Difficulty.values().length])
                .withLocation(new Point(-140.2 + i, 64 - i))
                .withName("Walk along highway " + i + " route")
                .withRegion("new zealand")
                .withDescription("Watch out for cars")
                .withWebpage("https://www.google.com/?q=" + i)
                .build();
    }

    @Override
    protected MapPointBuilder<WalkingRoute> beginFilterA() {
        return dao.create()
                .difficulty(Difficulty.EXPERT)
                .minTime(600)
                .maxTime(1000)
                .length(80_000)
                .routeType(WalkingRoute.RouteType.ONE_WAY);
    }

    @Override
    protected MapPointBuilder<WalkingRoute> beginFilterB() {
        return dao.create()
                .difficulty(Difficulty.EASY)
                .minTime(60)
                .maxTime(100)
                .length(3050)
                .routeType(WalkingRoute.RouteType.ONE_WAY);
    }

    @Override
    protected MapPointBuilder<WalkingRoute> beginFilterC() {
        return dao.create()
                .difficulty(Difficulty.EASY)
                .minTime(20)
                .maxTime(60)
                .length(800)
                .routeType(WalkingRoute.RouteType.EITHER);
    }

    @Override
    protected List<FilterTest<WalkingRoute>> getFilters() {
        List<FilterTest<WalkingRoute>> base = super.getFilters();
        base.addAll(
                List.of(
                        new FilterTest<>(
                                "difficulty",
                                newFilterBuilder().difficultiesAnyOf(List.of(Difficulty.EXPERT)),
                                filterA),
                        new FilterTest<>(
                                "difficulty2",
                                newFilterBuilder().difficultiesAnyOf(List.of(Difficulty.EASY)),
                                filterB,
                                filterC),
                        new FilterTest<>(
                                "minLength",
                                newFilterBuilder().minDistance(3000d),
                                filterA,
                                filterB),
                        new FilterTest<>(
                                "maxLength",
                                newFilterBuilder().maxDistance(4000d),
                                filterB,
                                filterC),
                        new FilterTest<>(
                                "middleLength",
                                newFilterBuilder().minDistance(700d).maxDistance(1000d),
                                filterC),
                        new FilterTest<>(
                                "exactLength",
                                newFilterBuilder().minDistance(80_000d).maxDistance(80_000d),
                                filterA),
                        new FilterTest<>(
                                "diffAndMin",
                                newFilterBuilder()
                                        .minDistance(1000d)
                                        .difficultiesAnyOf(
                                                List.of(Difficulty.EASY, Difficulty.INTERMEDIATE)),
                                filterB),
                        new FilterTest<>(
                                "diffAndMax",
                                newFilterBuilder()
                                        .maxDistance(1000d)
                                        .difficultiesAnyOf(List.of(Difficulty.EASY)),
                                filterC),
                        new FilterTest<>(
                                "diffAndName",
                                newFilterBuilder()
                                        .difficultiesAnyOf(List.of(Difficulty.EASY))
                                        .textQuery("marae"),
                                filterB),
                        new FilterTest<>(
                                "regionMinMax",
                                newFilterBuilder()
                                        .minDistance(1000d)
                                        .maxDistance(100_000d)
                                        .regionsAnyOf(List.of("pacific ocean")),
                                filterA)));
        return base;
    }

    @Test
    @Override
    void update() {
        WalkingRoute original =
                dao.create()
                        .length(500)
                        .routeType(WalkingRoute.RouteType.LOOP)
                        .minTime(50)
                        .maxTime(70)
                        .difficulty(Difficulty.EASY)
                        .withRegion("canterbury")
                        .withLocation(maraePoint)
                        .withName("Awesome Circuit")
                        .withDescription("Loop de loop de loop de loop de loop")
                        .build();

        WalkingRoute n =
                dao.update(original)
                        .length(600)
                        .maxTime(75)
                        .difficulty(Difficulty.INTERMEDIATE)
                        .withName("Less Awesome Circuit")
                        .withRegion("dunedin")
                        .withWebpage("https://lite.duckduckgo.com/lynx%20browser")
                        .build();

        assertEquals(n, dao.getById(original.getObjectId()));

        assertEquals(600, n.getLength());
        assertEquals(WalkingRoute.RouteType.LOOP, n.getRouteType());
        assertEquals(50, n.getMinTime());
        assertEquals(75, n.getMaxTime());
        assertEquals(Difficulty.INTERMEDIATE, n.getDifficulty());
        assertEquals(maraePoint, n.getLocation());
        assertEquals("Less Awesome Circuit", n.getName());
        assertEquals("dunedin", n.getRegion());
        assertEquals("Loop de loop de loop de loop de loop", n.getDescription());
        assertEquals("https://lite.duckduckgo.com/lynx%20browser", n.getWebpage());
    }
}
