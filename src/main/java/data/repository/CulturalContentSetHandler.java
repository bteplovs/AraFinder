package data.repository;

import data.CulturalContent;
import org.sql2o.ResultSetHandler;

import java.sql.ResultSet;
import java.sql.SQLException;

public class CulturalContentSetHandler implements ResultSetHandler<CulturalContent> {

    @Override
    public CulturalContent handle(ResultSet rs) throws SQLException {


        CulturalContent culturalContent = null;
        /*
        if (rs.getString("route")  != null) {
            culturalContent = new CulturalContent(
                    rs.getInt("content_id"),
                    rs.getString("image"),
                    rs.getString("text_info"),
                    rs.getString("url"),
                    rs.getInt("route")
            );
        } else if (rs.getString("campsite") != null) {
            culturalContent = new CulturalContent(
                    rs.getInt("content_id"),
                    rs.getString("image"),
                    rs.getString("text_info"),
                    rs.getString("url"),
                    rs.getInt("campsite")
            );
        } else if (rs.getString("hut") != null) {
            culturalContent = new CulturalContent(
                    rs.getInt("content_id"),
                    rs.getString("image"),
                    rs.getString("text_info"),
                    rs.getString("url"),
                    rs.getInt("hut")
            );
        } */
        return culturalContent;

    }
}
