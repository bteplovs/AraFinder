package data.dao;

import static org.junit.jupiter.api.Assertions.*;

import data.dao.builder.TripBuilder;
import data.model.Difficulty;
import data.model.Trip;
import data.model.WalkingRoute;
import data.repository.DatabaseManager;
import java.time.LocalDate;
import java.time.Month;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class TripDaoTest extends SqlDaoTest<Trip, TripBuilder, TripDao> {

    WalkingRoute testPointA;
    WalkingRoute testPointB;

    @Override
    protected TripDao makeDao(DatabaseManager database) {
        return new TripDao(database);
    }

    @Override
    protected Trip createObjectA() {
        return dao.create()
                .tripName("Fun times")
                .startDate(LocalDate.of(2024, 4, 5))
                .endDate(LocalDate.of(2024, 4, 7))
                .destination(testPointA)
                .build();
    }

    @Override
    protected Trip createObjectB() {
        return dao.create()
                .destination(testPointB)
                .tripName("Another fun trip")
                .startDate(LocalDate.of(2025, 9, 29))
                .endDate(LocalDate.of(2025, 10, 4))
                .build();
    }

    @Override
    protected Trip createObjectI(int i) {
        return dao.create()
                .tripName("Trip " + i)
                .startDate(LocalDate.of(2025, 10, 1 + i % 29))
                .endDate(LocalDate.of(2025, 11, 1 + (2 + i) % 29))
                .destination(i % 2 == 0 ? testPointA : testPointB)
                .build();
    }

    @Override
    protected int getId(Trip trip) {
        return trip.getId();
    }

    @Override
    protected void fillDatabase(DatabaseManager database) {
        WalkingRouteDao wd = new WalkingRouteDao(database);
        testPointA =
                wd.create()
                        .length(1000)
                        .minTime(20)
                        .maxTime(40)
                        .difficulty(Difficulty.EASY)
                        .withName("Te Tiriti O Waitangi Marae Circuit")
                        .withRegion("Waitangi")
                        .withLocation(maraePoint)
                        .withDescription("Ka pai")
                        .build();
        testPointB =
                wd.create()
                        .length(4000)
                        .difficulty(Difficulty.EXPERT)
                        .minTime(720)
                        .maxTime(1440)
                        .withName("Disappointment Island Trek")
                        .withRegion("Pacific Ocean")
                        .withDescription(":(")
                        .withLocation(dissaPOINTment)
                        .build();
    }

    @Test
    @Override
    void update() {
        Trip trip =
                dao.create()
                        .tripName("A disappointing trip")
                        .destination(testPointB)
                        .startDate(LocalDate.of(2021, Month.MARCH.getValue(), 26))
                        .endDate(LocalDate.of(2021, Month.MAY.getValue(), 27))
                        .gear(Map.of("Mask", true))
                        .build();

        Trip n =
                dao.update(trip)
                        .tripName("Disappointing trip")
                        .notes("It was kinda bad")
                        .startDate(LocalDate.of(2021, Month.FEBRUARY.getValue(), 6))
                        .gear(Map.of("Water", true))
                        .destination(testPointA)
                        .build();

        Trip updatedTrip = dao.getById(trip.getId());
        assertEquals(n, updatedTrip);

        assertNotNull(updatedTrip);

        assertEquals("Disappointing trip", updatedTrip.getTripName());
        assertEquals("It was kinda bad", updatedTrip.getNotes());
        assertEquals(LocalDate.of(2021, Month.FEBRUARY.getValue(), 6), updatedTrip.getStartDate());
        assertEquals(Map.of("Water", true), updatedTrip.getGear());
        assertEquals(testPointA, updatedTrip.getDestination());
    }
}
