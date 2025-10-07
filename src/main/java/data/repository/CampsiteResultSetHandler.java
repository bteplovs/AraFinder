package data.repository;

import data.model.Campsite;
import data.model.Point;
import java.net.MalformedURLException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.sql2o.ResultSetHandler;
import service.JsonConverter;

public class CampsiteResultSetHandler implements ResultSetHandler<Campsite> {

    @Override
    public Campsite handle(ResultSet resultSet) throws SQLException {

        try {
            return new Campsite(
                    resultSet.getInt("camp_id"),
                    resultSet.getString("name"),
                    resultSet.getString("description"),
                    new Point(
                            resultSet.getDouble("longitude"),
                            resultSet.getDouble("latitude"),
                            resultSet.getDouble("elevation")),
                    resultSet.getString("webpage"),
                    resultSet.getString("thumbnail") != null
                            ? new URL(resultSet.getString("thumbnail"))
                            : null,
                    resultSet.getString("region"),
                    resultSet.getBoolean("bookable"),
                    JsonConverter.toSet(resultSet.getString("facilities")),
                    resultSet.getString("category"),
                    JsonConverter.toSet(resultSet.getString("activities")),
                    JsonConverter.toSet(resultSet.getString("accessible_vehicles")));
        } catch (MalformedURLException e) {
            throw new SQLException("Invalid thumbnail URL", e);
        }
    }
}
