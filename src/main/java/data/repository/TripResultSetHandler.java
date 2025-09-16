package data.repository;

import data.Difficulty;
import data.WalkingRoute;
import org.sql2o.ResultSetHandler;

import service.JsonObjectConverter;
import data.Point;
import data.Trip;

import java.net.MalformedURLException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class TripResultSetHandler implements ResultSetHandler<Trip> {

    private final JsonObjectConverter jsonObjectConverter = new JsonObjectConverter();

    @Override
    public Trip handle(ResultSet rS) throws SQLException {
        try {
            Point location = new Point(rS.getDouble("longitude"), rS.getDouble("latitude"));
            URL thumbnail = rS.getString("thumbnail") != null ? new URL(rS.getString("thumbnail")) : null;

            Difficulty difficulty = Difficulty.valueOf(rS.getString("difficulty"));
            WalkingRoute.RouteType routeType = WalkingRoute.RouteType.valueOf(rS.getString("routeType").toUpperCase());
            int length = (int) rS.getDouble("length");
            int completionTime = Integer.parseInt(rS.getString("completionTime"));

            WalkingRoute destination = new WalkingRoute(
                    rS.getInt("route_id"),
                    rS.getString("route_name"),
                    rS.getString("description"),
                    location,
                    rS.getString("url"),
                    thumbnail,
                    rS.getString("route"),
                    length,
                    difficulty,
                    completionTime,
                    rS.getInt("minTime"),
                    rS.getInt("maxTime"),
                    routeType
            );

            HashMap<String, Boolean> gear = jsonObjectConverter.toMap(rS.getString("gear_list"));

            return new Trip(
                    rS.getInt("trip_id"),
                    rS.getString("trip_name"),
                    LocalDate.parse(rS.getString("start_date")),
                    LocalDate.parse(rS.getString("end_date")),
                    rS.getString("notes"),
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
