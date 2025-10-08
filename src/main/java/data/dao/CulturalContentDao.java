package data.dao;

import data.dao.builder.CulturalContentBuilder;
import data.filter.SqlSpecification;
import data.model.Campsite;
import data.model.CulturalContent;
import data.model.Hut;
import data.model.MapPoint;
import data.model.WalkingRoute;
import data.repository.CulturalContentSetHandler;
import data.repository.DatabaseManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/** A Dao for CRUD operations on {@link CulturalContent} in a database. */
@NotNullByDefault
public class CulturalContentDao implements SqlDao<CulturalContent, CulturalContentBuilder> {

    private final DatabaseManager database;

    public CulturalContentDao(DatabaseManager database) {
        this.database = database;
    }

    @Override
    public List<CulturalContent> get(SqlSpecification<CulturalContent> filter) {
        SqlCondition condition = filter.toSql("c");
        // language=SQLite
        String query = "SELECT * FROM cultural_content c WHERE " + condition.query();

        return database.querySql(query, condition.params(), new CulturalContentSetHandler());
    }

    @Override
    public List<CulturalContent> getAll() {
        return database.querySql(
                // language=SQLite
                "SELECT * from cultural_content", Map.of(), new CulturalContentSetHandler());
    }

    @Override
    public @Nullable CulturalContent getById(int id) {
        return database
                .querySql(
                        // language=SQLite
                        "SELECT * from cultural_content WHERE content_id = :id",
                        Map.of("id", id),
                        new CulturalContentSetHandler())
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public CulturalContentBuilder create() {
        return new Builder();
    }

    @Override
    public void createAll(List<CulturalContent> list) {
        throw new UnsupportedOperationException(
                "CulturalContent does not support mass creation due to requiring additional information (the MapPoint to attach to) to save!");
    }

    @Override
    public CulturalContentBuilder update(CulturalContent culturalContent) {
        return new Builder(culturalContent);
    }

    @Override
    public void delete(List<CulturalContent> list) {
        // language=SQLite
        String sql = "DELETE FROM cultural_content WHERE content_id = :id";

        List<Map<String, Object>> batchParameters =
                list.stream()
                        .map(content -> Map.<String, Object>of("id", content.getId()))
                        .toList();

        database.runBatchedSql(sql, batchParameters);
    }

    protected class Builder implements CulturalContentBuilder {

        @Nullable private Integer id;
        @Nullable private String image;
        @Nullable private String info;
        @Nullable private String maoriInfo;
        @Nullable private String url;
        @Nullable private MapPoint point;

        public Builder(CulturalContent culturalContent) {
            this.id = culturalContent.getId();
            this.image = culturalContent.getImage();
            this.info = culturalContent.getInfo();
            this.maoriInfo = culturalContent.getMaoriInfo();
            this.url = culturalContent.getUrl();
        }

        public Builder() {}

        @Override
        public CulturalContentBuilder image(String image) {
            this.image = image;
            return this;
        }

        @Override
        public CulturalContentBuilder info(String info) {
            this.info = info;
            return this;
        }

        @Override
        public CulturalContentBuilder maoriInfo(String maoriInfo) {
            this.maoriInfo = maoriInfo;
            return this;
        }

        @Override
        public CulturalContentBuilder url(String url) {
            this.url = url;
            return this;
        }

        @Override
        public CulturalContentBuilder point(MapPoint point) {
            this.point = point;
            return this;
        }

        @Override
        public CulturalContent build() {
            // language=SQLite
            String sql =
                    """
                INSERT OR REPLACE INTO cultural_content (
                    content_id, image, text_info, maori_text_info, url, campsite, hut, walking_route
                ) VALUES ( :objectId, :image, :textInfo, :maoriTextInfo, :url, :campsite, :hut, :walking_route)
                """;

            if (point == null)
                // CulturalContent do not know their MapPoint id so you MUST set it in the builder!
                throw new IllegalStateException(
                        "Cannot save CulturalContent without a MapPoint to attach to!");
            if (info == null) {
                throw new IllegalStateException(
                        "Cannot save CulturalContent without information to attach to!");
            }
            if (maoriInfo == null) {
                throw new IllegalStateException(
                        "Cannot save CulturalContent without maoriInfo to attach to!"
                );
            }

            Map<String, @Nullable Object> map = new HashMap<>();
            map.put("objectId", id);
            map.put("image", image);
            map.put("textInfo", info);
            map.put("maoriTextInfo", maoriInfo);
            map.put("url", url);
            switch (point) {
                case Campsite _c -> map.put("campsite", point.getObjectId());
                case Hut _h -> map.put("hut", point.getObjectId());
                case WalkingRoute _w -> map.put("walking_route", point.getObjectId());
                default ->
                        throw new IllegalStateException(
                                "Unexpected subclass of MapPoint: "
                                        + point.getClass()
                                        + "; Object: "
                                        + point);
            }

            int id = database.insertAndGetId(sql, map);

            return new CulturalContent(id, image, info, maoriInfo, url);
        }
    }
}
