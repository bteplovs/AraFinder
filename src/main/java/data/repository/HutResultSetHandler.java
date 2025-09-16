package data.repository;


import data.Hut;
import data.Point;
import org.sql2o.ResultSetHandler;
import service.JsonArrayConverter;

import java.net.MalformedURLException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HutResultSetHandler implements ResultSetHandler<Hut> {

    private final JsonArrayConverter converter = new JsonArrayConverter();

    @Override
    public Hut handle(ResultSet rs) throws SQLException {

        try {
            return new Hut(
                    rs.getInt("hut_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    new Point(rs.getDouble("longitude"),
                            rs.getDouble("latitude")),
                    rs.getString("webpage"),
                    rs.getString("thumbnail") != null ? new URL(rs.getString("thumbnail")) : null,
                    rs.getString("place"),
                    rs.getString("region"),
                    rs.getBoolean("bookable"),
                    converter.toSet(rs.getString("facilities"))
            );
        } catch (MalformedURLException e) {
            throw new SQLException("Invalid thumbnail URL", e);
        }
    }
}
