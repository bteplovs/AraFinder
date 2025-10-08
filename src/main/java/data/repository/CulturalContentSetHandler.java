package data.repository;

import data.model.CulturalContent;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.sql2o.ResultSetHandler;

public class CulturalContentSetHandler implements ResultSetHandler<CulturalContent> {

    @Override
    public CulturalContent handle(ResultSet rs) throws SQLException {
        return new CulturalContent(
                rs.getInt("content_id"),
                rs.getString("image"),
                rs.getString("text_info"),
                rs.getString("maori_text_info"),
                rs.getString("url"));
    }
}
