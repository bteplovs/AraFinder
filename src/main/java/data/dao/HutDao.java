package data.dao;

import data.dao.builder.HutBuilder;
import data.filter.SqlSpecification;
import data.model.Hut;
import data.repository.DatabaseManager;
import data.repository.HutResultSetHandler;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.sql2o.ResultSetHandler;
import service.JsonConverter;

/** A Dao for CRUD operations on {@link Hut}s in a database. */
@NotNullByDefault
public class HutDao extends MapPointDao<Hut, HutBuilder> {
    public HutDao(DatabaseManager database) {
        super(database);
    }

    @Override
    protected String idColumnName() {
        return "hut_id";
    }

    @Override
    protected String tableName() {
        return "huts";
    }

    @Override
    protected ResultSetHandler<Hut> getResultSetHandler() {
        return new HutResultSetHandler();
    }

    @Override
    public List<Hut> get(SqlSpecification<Hut> filter) {
        SqlCondition condition = filter.toSql("c");
        String query = "SELECT * FROM huts c WHERE " + condition.query();

        return database.querySql(query, condition.params(), getResultSetHandler());
    }

    @Override
    public HutBuilder create() {
        return new Builder();
    }

    @Override
    public void createAll(List<Hut> list) {
        // language=SQLite
        String sql =
                """
                    INSERT OR REPLACE INTO huts (
                        hut_id, name, description, latitude, longitude, elevation, webpage, thumbnail,
                        place, region, bookable, facilities
                    ) VALUES (
                        :objectId, :name, :description, :latitude, :longitude, :elevation, :webpage, :thumbnail,
                        :place, :region, :bookable, :facilities
                    )
                """;

        List<Map<String, Object>> batchParameters =
                list.stream()
                        .map(
                                hut -> {
                                    Map<String, @Nullable Object> map = new HashMap<>();
                                    map.put(
                                            "objectId",
                                            hut.getObjectId() == -1 ? null : hut.getObjectId());
                                    map.put("name", hut.getName());
                                    map.put("description", hut.getDescription());
                                    map.put("latitude", hut.getLocation().getLatitude());
                                    map.put("longitude", hut.getLocation().getLongitude());
                                    map.put("elevation", hut.getLocation().getElevation());
                                    map.put("webpage", hut.getWebpage());
                                    map.put("thumbnail", hut.getThumbnail().toString());
                                    map.put("region", hut.getRegion());
                                    map.put("bookable", hut.isBookable());
                                    map.put(
                                            "facilities",
                                            JsonConverter.setToJsonString(hut.getFacilities()));
                                    return map;
                                })
                        .toList();

        database.runBatchedSql(sql, batchParameters);
    }

    @Override
    public HutBuilder update(Hut hut) {
        return new Builder(hut);
    }

    @SuppressWarnings("unused")
    protected class Builder extends MapPointDao.Builder<Hut> implements HutBuilder {

        @Nullable private Boolean bookable;
        @Nullable private Set<String> facilities;

        /** @param hut The Hut with which to prefill this builder with values from. */
        protected Builder(Hut hut) {
            super(hut);
            this.bookable = hut.isBookable();
            this.facilities = hut.getFacilities();
        }

        /** Make a builder for a new object with a new unique id */
        protected Builder() {
            super();
        }

        @Override
        public Builder withBookable(@Nullable Boolean bookable) {
            this.bookable = bookable;
            return this;
        }

        @Override
        public Builder withFacilities(@Nullable Set<String> facilities) {
            this.facilities = facilities;
            return this;
        }

        @Override
        public Hut build() {
            // language=SQLite
            String sql =
                    """
                        INSERT OR REPLACE INTO huts (
                            hut_id, name, description, latitude, longitude, elevation, webpage, thumbnail,
                            region, bookable, facilities
                        ) VALUES (
                            :objectId, :name, :description, :latitude, :longitude, :elevation, :webpage, :thumbnail,
                            :region, :bookable, :facilities
                        )
                    """;

            if (bookable == null)
                throw new IllegalStateException("Cannot build hut without bookable!");

            Map<String, @Nullable Object> params = super.getCommonParams();
            params.put("bookable", bookable);
            params.put("facilities", JsonConverter.setToJsonString(facilities));

            int id = database.insertAndGetId(sql, params);

            return new Hut(
                    id,
                    name,
                    description,
                    location,
                    webpage,
                    thumbnail,
                    region,
                    bookable,
                    facilities == null ? Set.of() : facilities);
        }
    }
}
