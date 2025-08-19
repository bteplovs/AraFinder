package data.dao;

import data.CulturalContent;
import data.Dao;
import filter.FilterParameters;

import java.util.List;

public class CulturalContentDao implements Dao<CulturalContent> {
    @Override
    public List<CulturalContent> get(FilterParameters filterParameters) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public List<CulturalContent> getAll() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void save(CulturalContent culturalContent) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void delete(CulturalContent culturalContent) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void deleteAll(FilterParameters filterParameters) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
