package data.repository;

import data.model.Difficulty;
import data.model.Point;
import data.model.WalkingRoute;
import java.net.MalformedURLException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.sql2o.ResultSetHandler;

public class WalkingRouteResultSetHandler implements ResultSetHandler<WalkingRoute> {
    @Override
    public WalkingRoute handle(ResultSet resultSet) throws SQLException {

        Point point =
                new Point(
                        resultSet.getDouble("longitude"),
                        resultSet.getDouble("latitude"),
                        resultSet.getDouble("elevation"));
        String route = resultSet.getString("route");

        Difficulty difficulty = Difficulty.valueOf(resultSet.getString("difficulty"));
        String routeTypeString = resultSet.getString("routeType");
        WalkingRoute.RouteType type =
                routeTypeString == null ? null : WalkingRoute.RouteType.valueOf(routeTypeString);

        try {
            return new WalkingRoute(
                    resultSet.getInt("route_id"),
                    resultSet.getString("name"),
                    resultSet.getString("description"),
                    point,
                    resultSet.getString("webpage"),
                    resultSet.getString("thumbnail") != null
                            ? new URL(resultSet.getString("thumbnail"))
                            : null,
                    resultSet.getString("region"),
                    route,
                    resultSet.getInt("length"),
                    difficulty,
                    resultSet.getInt("minTime"),
                    resultSet.getInt("maxTime"),
                    type);
        } catch (MalformedURLException e) {
            throw new SQLException("Invalid thumbnail URL", e);
        }
    }
}
