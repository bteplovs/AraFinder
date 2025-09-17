package data.repository;

import data.Campsite;
import data.Point;
import data.SimpleDao;
import org.sql2o.ResultSetHandler;
import service.JsonArrayConverter;

import java.net.MalformedURLException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CampsiteResultSetHandler implements ResultSetHandler<Campsite> {

    private final JsonArrayConverter converter = new JsonArrayConverter();

    @Override
    public Campsite handle(ResultSet resultSet) throws SQLException {

        try {
            return new Campsite(
                    resultSet.getInt("camp_id"),
                    resultSet.getString("name"),
                    resultSet.getString("description"),
                    new Point(resultSet.getDouble("longitude"),
                            resultSet.getDouble("latitude")),
                    resultSet.getString("webpage"),
                    resultSet.getString("thumbnail") != null ? new URL(resultSet.getString("thumbnail")) : null,
                    resultSet.getString("region"),
                    resultSet.getString("place"),
                    resultSet.getBoolean("bookable"),
                    converter.toSet(resultSet.getString("facilities")),
                    resultSet.getString("category"),
                    converter.toSet(resultSet.getString("activities")),
                    converter.toSet(resultSet.getString("accessible_vehicles"))
            );
        } catch (MalformedURLException e) {
            throw new SQLException("Invalid thumbnail URL", e);
        }
    }
}