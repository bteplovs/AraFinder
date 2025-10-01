package data.dao;

import data.dao.builder.TripBuilder;
import data.model.Difficulty;
import data.model.MapPoint;
import data.model.Point;
import data.model.Trip;
import data.model.WalkingRoute;
import data.repository.DatabaseManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class TripDaoTest extends SqlDaoTest<Trip, TripBuilder, TripDao> {

    // way to prefill a mappoint
    // way to clear all tables
    // way to fill non-unique bits with filler values
    // way to fill unique bits with generated values from 'seed'?

    TripDao tripDao;
    WalkingRoute testPointA;
    WalkingRoute testPointB;

    @BeforeEach
    public void setup() {
        DatabaseManager db = emptyDatabase();
        tripDao = new TripDao(db);

        WalkingRouteDao wd = new WalkingRouteDao(db);
        testPointA = wd.create()
                .length(1000)
                .minTime(20)
                .maxTime(40)
                .difficulty(Difficulty.EASY)
                .withName("Te Tiriti O Waitangi Marae Circuit")
                .withRegion("Waitangi")
                .withLocation(new Point(-35.2747458877657, 174.079156585252))
                .withDescription("Ka pai")
                .build();
        testPointB = wd.create()
                .length(4000)
                .difficulty(Difficulty.EXPERT)
                .minTime(720)
                .maxTime(1440)
                .withName("Disappointment Island Trek")
                .withRegion("Pacific Ocean")
                .withDescription(":(")
                .withLocation(new Point(-50.60362522772499, 165.9869932060928))
                .build();
    }

    @Test
    void getById() {
        Trip trip = tripDao.create()
                .tripName("Fun times")
                .startDate(LocalDate.of(2024, 4, 5))
                .endDate(LocalDate.of(2024, 4, 7))
                .destination(testPointA)
                .build();

        assertEquals(trip, tripDao.getById(trip.getId()));
    }

    @Test
    void idsAreUnique() {
        Trip a = tripDao.create()
                .destination(testPointA)
                .tripName("A fun trip")
                .startDate(LocalDate.of(2025, 10, 4))
                .endDate(LocalDate.of(2025, 10, 6))
                .build();
        Trip b = tripDao.create()
                .destination(testPointB)
                .tripName("Another fun trip")
                .startDate(LocalDate.of(2025, 9, 29))
                .endDate(LocalDate.of(2025, 10, 4))
                .build();

        assertNotEquals(a.getId(), b.getId());
    }


    @Test
    void getAll() {
        List<Trip> trips = new ArrayList<>(10);
        for (int i = 1; i < 25; i++) {
            trips.add(
                    tripDao.create()
                            .tripName("Trip " + i)
                            .startDate(LocalDate.of(2025, 10, i))
                            .endDate(LocalDate.of(2025, 10, 2 + i))
                            .destination(i % 2 == 0 ? testPointA : testPointB)
                            .build());
        }

        List<Trip> result = new ArrayList<>(tripDao.getAll());
        trips.sort(Comparator.comparing(Trip::getId));
        result.sort(Comparator.comparingInt(Trip::getId));
        assertEquals(trips, result);
    }

    @Test
    void update() {
        Trip trip = tripDao.create()
                .tripName("A disappointing trip")
                .destination(testPointB)
                .startDate(LocalDate.of(2021, Month.MARCH.getValue(), 26))
                .endDate(LocalDate.of(2021, Month.MAY.getValue(), 27))
                .gear(Map.of("Mask", true))
                .build();

        tripDao.update(trip)
                .tripName("Disappointing trip")
                .notes("It was kinda bad")
                .startDate(LocalDate.of(2021, Month.FEBRUARY.getValue(), 6))
                .gear(Map.of("Water", true))
                .destination(testPointA)
                .build();

        Trip updatedTrip = tripDao.getById(trip.getId());

        assertNotNull(updatedTrip);

        assertEquals("Disappointing trip", updatedTrip.getTripName());
        assertEquals("It was kinda bad", updatedTrip.getNotes());
        assertEquals(LocalDate.of(2021, Month.FEBRUARY.getValue(), 6), updatedTrip.getStartDate());
        assertEquals(Map.of("Water", true), updatedTrip.getGear());
        assertEquals(testPointA, updatedTrip.getDestination());
    }

    @Test
    void deleteAll() {
        tripDao.create()
                .tripName("Disappointing trip")
                .destination(testPointA)
                .startDate(LocalDate.of(2021, Month.FEBRUARY.getValue(), 6))
                .endDate(LocalDate.of(2021, Month.MAY.getValue(), 27))
                .gear(Map.of("Water", true))
                .build();
        tripDao.delete(tripDao.getAll());

        assertEquals(List.of(), tripDao.getAll());
    }


    @Test
    void deleteOne() {
        tripDao.create()
                .tripName("Disappointing trip")
                .destination(testPointB)
                .startDate(LocalDate.of(2021, 1, 6))
                .endDate(LocalDate.of(2021, 1, 27))
                .notes("I am safe")
                .build();
        tripDao.create()
                .tripName("Water trip")
                .destination(testPointB)
                .startDate(LocalDate.of(2021, 1, 6))
                .endDate(LocalDate.of(2021, 1, 27))
                .notes("I am still safe")
                .build();
        Trip danger = tripDao.create()
                .tripName("Fire trip")
                .destination(testPointA)
                .startDate(LocalDate.of(2023, 1, 6))
                .endDate(LocalDate.of(2023, 2, 1))
                .notes("this is fune")
                .build();
        tripDao.create()
                .tripName("Happy trip")
                .destination(testPointA)
                .startDate(LocalDate.of(1988, 12, 25))
                .endDate(LocalDate.of(1989, 1, 5))
                .build();

        tripDao.delete(danger);

        List<Trip> result = tripDao.getAll();
        assertFalse(result.contains(danger), () -> String.format("Result list %s contains %s!", result, danger));
    }

    @Test
    void deleteAllButOne() {
        Trip a = tripDao.create()
                .tripName("Disappointing trip")
                .destination(testPointB)
                .startDate(LocalDate.of(2021, 1, 6))
                .endDate(LocalDate.of(2021, 1, 27))
                .notes("I am safe")
                .build();
        Trip b = tripDao.create()
                .tripName("Water trip")
                .destination(testPointB)
                .startDate(LocalDate.of(2021, 1, 6))
                .endDate(LocalDate.of(2021, 1, 27))
                .notes("I am still safe")
                .build();
        Trip safe = tripDao.create()
                .tripName("Fire trip")
                .destination(testPointA)
                .startDate(LocalDate.of(2023, 1, 6))
                .endDate(LocalDate.of(2023, 2, 1))
                .notes("this is fune")
                .build();
        Trip c = tripDao.create()
                .tripName("Happy trip")
                .destination(testPointA)
                .startDate(LocalDate.of(1988, 12, 25))
                .endDate(LocalDate.of(1989, 1, 5))
                .build();

        tripDao.delete(List.of(a, b, c));

        List<Trip> result = tripDao.getAll();
        assertEquals(List.of(safe), result);
    }




}
