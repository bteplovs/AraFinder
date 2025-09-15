package data;

import data.repository.DatabaseManager;
import filter.FilterParameters;
import org.apache.commons.lang3.NotImplementedException;

import java.time.LocalDate;
import java.util.List;

/**
 * A data access object implementation for accessing and modifying data stored via a database.
 */
public class DatabaseDao implements Dao {

    private final DatabaseManager database;

    public DatabaseDao(DatabaseManager database) {
        this.database = database;
    }


    @Override
    public List<Hut> getHuts(FilterParameters filterParameters) {
        throw new NotImplementedException();
    }

    @Override
    public void saveHuts(List<Hut> huts) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteHuts(List<Hut> huts) {
        throw new NotImplementedException();
    }

    @Override
    public List<Campsite> getCampsites(FilterParameters filterParameters) {
        throw new NotImplementedException();
    }

    @Override
    public void saveCampsites(List<Campsite> campsites) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteCampsites(List<Campsite> campsites) {
        throw new NotImplementedException();
    }

    @Override
    public List<WalkingRoute> getWalkingRoutes(FilterParameters filterParameters) {
        throw new NotImplementedException();
    }

    @Override
    public void saveWalkingRoutes(List<WalkingRoute> walkingRoutes) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteWalkingRoutes(List<WalkingRoute> walkingRoutes) {
        throw new NotImplementedException();
    }

    @Override
    public List<CulturalContent> getCulturalContent(MapPoint point) {
        throw new NotImplementedException();
    }

    @Override
    public List<CulturalContent> getCulturalContent(MapRoute route) {
        throw new NotImplementedException();
    }

    @Override
    public List<CulturalContent> getAllCulturalContent() {
        throw new NotImplementedException();
    }

    @Override
    public void saveCulturalContent(MapPoint point, CulturalContent culturalContent) {
        throw new NotImplementedException();
    }

    @Override
    public void saveCulturalContent(MapRoute route, CulturalContent culturalContent) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteCulturalContent(MapPoint point) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteCulturalContent(MapRoute route) {
        throw new NotImplementedException();
    }

    @Override
    public List<Trip> getTrips() {
        throw new NotImplementedException();
    }

    @Override
    public void saveTrip(Trip trip) {
        throw new NotImplementedException();
    }

    @Override
    public Trip saveNewTrip(String tripName, LocalDate startDate, LocalDate endDate, MapPoint destination) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteTrip(Trip trip) {
        throw new NotImplementedException();
    }
}
