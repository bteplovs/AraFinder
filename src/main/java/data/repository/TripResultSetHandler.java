package data.repository;

import data.Difficulty;
import data.WalkingRoute;
import org.sql2o.ResultSetHandler;

import data.Point;
import data.Trip;
import service.JsonConverter;

import java.net.MalformedURLException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;


public class TripResultSetHandler implements ResultSetHandler<Trip> {

    @Override
    public Trip handle(ResultSet resultSet) throws SQLException {
        try {
            Point location = new Point(resultSet.getDouble("longitude"), resultSet.getDouble("latitude"));
            URL thumbnail = resultSet.getString("thumbnail") != null ? new URL(resultSet.getString("thumbnail")) : null;

            Difficulty difficulty = Difficulty.valueOf(resultSet.getString("difficulty"));
            WalkingRoute.RouteType routeType = WalkingRoute.RouteType.valueOf(resultSet.getString("routeType").toUpperCase());
            int length = (int) resultSet.getInt("length");


            WalkingRoute destination = new WalkingRoute(
                    resultSet.getInt("route_id"),
                    resultSet.getString("route_name"),
                    resultSet.getString("description"),
                    location,
                    resultSet.getString("thumbnail"),
                    thumbnail,
                    resultSet.getString("region"),
                    resultSet.getString("route"),
                    length,
                    difficulty,
                    resultSet.getInt("minTime"),
                    resultSet.getInt("maxTime"),
                    routeType
            );

            Map<String, Boolean> gear = JsonConverter.toMap(resultSet.getString("gear_list"));

            return new Trip(
                    resultSet.getInt("trip_id"),
                    resultSet.getString("trip_name"),
                    LocalDate.parse(resultSet.getString("start_date")),
                    LocalDate.parse(resultSet.getString("end_date")),
                    resultSet.getString("notes"),
                    gear,
                    destination
            );

        } catch (MalformedURLException e) {
            throw new SQLException("Invalid thumbnail URL for route", e);
        } catch (NumberFormatException e) {
            throw new SQLException("Could not parse completionTime from database", e);
        }
    }
}
