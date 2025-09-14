package data.dao;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import data.WalkingRoute;
import data.WalkingRoute.Difficulty;
import filter.FilterParameters;
import service.CompletionTimeNormaliser;
import service.DifficultyNormaliser;


import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;


public class WalkingRouteDao implements Dao<WalkingRoute> {

    // TODO: For Deliverable 1 this is implemented as a list. in future will be a db connection.
    private List<WalkingRoute> walkingRoutes;

    public WalkingRouteDao() {

        // TODO: Implement this properly. This DAO will not read all WalkingRoutes into a list and instead will use a DB.

        this.walkingRoutes = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream("/data/sample-walking-data.csv"))))) {
            reader.readNext(); // Skip header
            String[] line;

            while ((line = reader.readNext()) != null) {
                EnumSet<Difficulty> difficulty = DifficultyNormaliser.normalise(line[3]);
                CompletionTimeNormaliser.CompletionTime completionTime = CompletionTimeNormaliser.parse(line[4]);
                walkingRoutes.add(new WalkingRoute(Integer.parseInt(line[0]), line[1], line[2], difficulty, completionTime));
            }
        } catch (IOException | CsvValidationException e) {
            e.printStackTrace();
            System.err.println("Error Reading CSV file:" + e.getMessage());
        }
    }

    @Override
    public List<WalkingRoute> get(FilterParameters filterParameters) {
        return walkingRoutes;
    }

    @Override
    public List<WalkingRoute> getAll() {
        return walkingRoutes;
    }

    @Override
    public void save(WalkingRoute walkingRoute) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void delete(WalkingRoute walkingRoute) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void deleteAll(FilterParameters filterParameters) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
