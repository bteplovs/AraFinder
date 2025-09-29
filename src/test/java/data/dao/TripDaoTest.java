package data.dao;

import data.dao.builder.TripBuilder;
import data.model.MapPoint;
import data.model.Trip;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class TripDaoTest extends SqlDaoTest<Trip, TripBuilder, TripDao> {

    // way to prefill a mappoint
    // way to clear all tables
    // way to fill non-unique bits with filler values
    // way to fill unique bits with generated values from 'seed'?

    private final MapPoint fakePoint;

    private TripDao getEmptyDao() {
        return new TripDao(emptyDatabase());
    }

    @Test
    void idsAreUnique() {
        TripDao trips = getEmptyDao();
        Trip a = trips.create()
                .destination(fakePoint)
                .tripName("A fun trip")
                .startDate(LocalDate.of(2005, 10, 4))
                .endDate(LocalDate.ofInstant(Instant.now(), ZoneId.systemDefault()))
                .build();
        Trip b = trips.create()
                .destination(fakePoint)
                .tripName("Another fun trip")
                .startDate(LocalDate.of(2010, 10, 4))
                .endDate(LocalDate.ofInstant(Instant.now(), ZoneId.systemDefault()))
                .build();
        assertNotEquals(a.getId(), b.getId());
    }
}
