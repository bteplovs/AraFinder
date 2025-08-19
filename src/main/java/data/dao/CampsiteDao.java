package data.dao;

import data.Campsite;
import data.Dao;
import filter.FilterParameters;

import java.util.List;

public class CampsiteDao implements Dao<Campsite> {
    @Override
    public List<Campsite> get(FilterParameters filterParameters) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public List<Campsite> getAll() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void save(Campsite campsite) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void delete(Campsite campsite) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void deleteAll(FilterParameters filterParameters) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
