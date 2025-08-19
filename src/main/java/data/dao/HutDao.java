package data.dao;

import data.Dao;
import data.Hut;
import filter.FilterParameters;

import java.util.List;

public class HutDao implements Dao<Hut> {
    @Override
    public List<Hut> get(FilterParameters filterParameters) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public List<Hut> getAll() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void save(Hut hut) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void delete(Hut hut) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void deleteAll(FilterParameters filterParameters) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
