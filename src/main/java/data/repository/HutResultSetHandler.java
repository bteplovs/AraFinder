package data.repository;

import data.model.Hut;
import data.model.Point;
import java.net.MalformedURLException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.sql2o.ResultSetHandler;
import service.JsonConverter;

public class HutResultSetHandler implements ResultSetHandler<Hut> {

    @Override
    public Hut handle(ResultSet rs) throws SQLException {

        try {
            return new Hut(
                    rs.getInt("hut_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    new Point(
                            rs.getDouble("longitude"),
                            rs.getDouble("latitude"),
                            rs.getDouble("elevation")),
                    rs.getString("webpage"),
                    rs.getString("thumbnail") != null ? new URL(rs.getString("thumbnail")) : null,
                    rs.getString("region"),
                    rs.getBoolean("bookable"),
                    JsonConverter.toSet(rs.getString("facilities")));
        } catch (MalformedURLException e) {
            throw new SQLException("Invalid thumbnail URL", e);
        }
    }
}
