package data.dao;

import data.Dao;
import data.Trip;
import filter.FilterParameters;

import java.util.List;

public class TripDao implements Dao<Trip> {
    @Override
    public List<Trip> get(FilterParameters filterParameters) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public List<Trip> getAll() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void save(Trip trip) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void delete(Trip trip) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void deleteAll(FilterParameters filterParameters) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
