package data.repository;

import data.Campsite;
import data.Difficulty;
import data.Point;
import data.WalkingRoute;
import org.sql2o.ResultSetHandler;

import java.net.MalformedURLException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;

public class WalkingRouteResultSetHandler implements ResultSetHandler<WalkingRoute> {
    @Override
    public WalkingRoute handle(ResultSet resultSet) throws SQLException {

        Point point = new Point(resultSet.getDouble("longitude"),
                resultSet.getDouble("latitude"));

        String route = resultSet.getString("route");
        Difficulty difficulty = Difficulty.valueOf(resultSet.getString("difficulty"));
        WalkingRoute.RouteType type = WalkingRoute.RouteType.valueOf(resultSet.getString("type"));

        try {
            return new WalkingRoute(
                    resultSet.getInt("route_id"),
                    resultSet.getString("name"),
                    resultSet.getString("description"),
                    point,
                    resultSet.getString("webpage"),
                    resultSet.getString("thumbnail") != null ? new URL(resultSet.getString("thumbnail")) : null,
                    resultSet.getString("region"),
                    route,
                    resultSet.getInt("length"),
                    difficulty,
                    resultSet.getInt("minTime"),
                    resultSet.getInt("maxTime"),
                    type
            );
        } catch (MalformedURLException e) {
            throw new SQLException("Invalid thumbnail URL", e);
        }
    }
}
