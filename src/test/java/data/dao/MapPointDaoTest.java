package data.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import data.dao.builder.MapPointBuilder;
import data.filter.FilterBuilder;
import data.filter.SqlSpecification;
import data.model.MapPoint;
import data.model.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

@SuppressWarnings("NullableProblems")
public abstract class MapPointDaoTest<
                T extends MapPoint, B extends MapPointBuilder<T>, S extends MapPointDao<T, B>>
        extends SqlDaoTest<T, B, S> {

    protected T filterA;
    protected T filterB;
    protected T filterC;

    @Override
    protected final int getId(T t) {
        return t.getObjectId();
    }

    protected abstract MapPointBuilder<T> beginFilterA();

    protected abstract MapPointBuilder<T> beginFilterB();

    protected abstract MapPointBuilder<T> beginFilterC();

    protected record FilterTest<T extends MapPoint>(
            String name, SqlSpecification<T> spec, T... expected) {
        @SafeVarargs
        public FilterTest {}

        @SafeVarargs
        public FilterTest(String name, FilterBuilder<T> filter, T... expected) {
            this(name, filter.build(), expected);
        }
    }

    protected abstract FilterBuilder<T> newFilterBuilder();

    protected List<FilterTest<T>> getFilters() {
        return new ArrayList<>(
                List.of(
                        new FilterTest<>("empty", newFilterBuilder(), filterA, filterB, filterC),
                        new FilterTest<>(
                                "textQuery",
                                newFilterBuilder().textQuery("Disappointment"),
                                filterA),
                        new FilterTest<>(
                                "textQuery2", newFilterBuilder().textQuery("te"), filterB, filterC),
                        new FilterTest<>(
                                "region",
                                newFilterBuilder().regionsAnyOf(List.of("moon")),
                                filterC),
                        new FilterTest<>(
                                "region2",
                                newFilterBuilder()
                                        .regionsAnyOf(List.of("waitangi", "pacific ocean")),
                                filterA,
                                filterB),
                        new FilterTest<>(
                                "textAndRegion",
                                newFilterBuilder()
                                        .textQuery("of")
                                        .regionsAnyOf(Set.of("pacific ocean")),
                                filterA)));
    }

    @Test // this is effectively ~30 different tests, but writing it like this makes it a lot easier
    // to write these tests
    void runFilterTests() {
        filterA =
                beginFilterA()
                        .withLocation(dissaPOINTment)
                        .withRegion("pacific ocean")
                        .withName("Place of Disappointment")
                        .build();
        filterB =
                beginFilterB()
                        .withLocation(maraePoint)
                        .withWebpage("https://web.site")
                        .withName("Te Tiriti O Waitangi Marae")
                        .withDescription(
                                "While its not bookable, turning up unannounced might not be a good idea")
                        .withRegion("Waitangi")
                        .build();
        filterC =
                beginFilterC()
                        .withRegion("Moon")
                        .withLocation(new Point(49.52, 60.25, 0.0))
                        .withName("Site of Moon")
                        .withDescription("Note: Requires space suit")
                        .withWebpage("https://example.co.nz/moon-site.html")
                        .build();

        for (var filter : getFilters()) {
            List<T> expected = new ArrayList<>(Arrays.asList(filter.expected()));
            List<T> results = new ArrayList<>(dao.get(filter.spec));

            expected.sort(Comparator.comparingInt(this::getId));
            results.sort(Comparator.comparingInt(this::getId));

            assertEquals(
                    expected,
                    results,
                    () ->
                            "Filter "
                                    + filter.name
                                    + " failed! \nExpect:\t"
                                    + expected
                                    + "\nActual:\t"
                                    + results);
        }
    }
}
