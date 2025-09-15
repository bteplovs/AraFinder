package data.repository;

import data.Campsite;
import data.Point;
import org.sql2o.ResultSetHandler;
import org.sql2o.converters.ConverterException;
import service.JsonArrayConverter;

import java.net.MalformedURLException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CampsiteResultSetHandler implements ResultSetHandler<Campsite> {

    private final JsonArrayConverter converter = new JsonArrayConverter();

    @Override
    public Campsite handle(ResultSet rs) throws SQLException {

        try {
            return new Campsite(
                    rs.getInt("camp_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    new Point(rs.getDouble("longitude"),
                            rs.getDouble("latitude")),
                    rs.getString("webpage"),
                    rs.getString("thumbnail") != null ? new URL(rs.getString("thumbnail")) : null,
                    rs.getString("place"),
                    rs.getString("region"),
                    rs.getBoolean("bookable"),
                    converter.convert(rs.getString("facilities")),
                    rs.getString("category"),
                    converter.convert(rs.getString("activities")),
                    converter.convert(rs.getString("accessible_vehicles"))
            );
        } catch (MalformedURLException | ConverterException e) {
            throw new SQLException("Invalid thumbnail URL", e);
        }
    }
}