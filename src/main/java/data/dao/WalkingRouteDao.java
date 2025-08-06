package data.dao;

import data.WalkingRoute;
import filter.FilterParameters;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class WalkingRouteDao implements Dao<WalkingRoute> {

    // TODO: For Deliverable 1 this is implemented as a list. in future will be a db connection.
    private List<WalkingRoute> walkingRoutes;


    public WalkingRouteDao() {

        // TODO: Implement this properly. This DAO will not read all WalkingRoutes into a list and instead will use a DB.

        this.walkingRoutes = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream("/data/sample-walking-data.csv"))))) {
            String line;
            br.readLine(); // skip header


            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                walkingRoutes.add(new WalkingRoute(Integer.parseInt(values[0]), values[1], values[2], values[3], values[4]));
            }


        } catch (
                IOException e) {
            System.err.println("Error Reading CSV file:" + e.getMessage());
        }


    }

    @Override
    public List<WalkingRoute> get(FilterParameters filterParameters) {
        return List.of();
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
