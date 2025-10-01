package data.dao;

import data.dao.builder.TripBuilder;
import data.filter.SqlSpecification;
import data.model.MapPoint;
import data.model.Trip;
import data.model.WalkingRoute;
import data.repository.DatabaseManager;
import data.repository.TripResultSetHandler;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import service.JsonConverter;

/** A Dap for CRUD operations on {@link Trip}s in a database. */
@NotNullByDefault
public class TripDao implements SqlDao<Trip, TripBuilder> {

    protected final DatabaseManager database;

    public TripDao(DatabaseManager database) {
        this.database = database;
    }

    @Override
    public List<Trip> get(SqlSpecification<Trip> filter) {
        SqlCondition condition = filter.toSql("c");
        String query = "SELECT * FROM trips c WHERE " + condition.query();

        return database.querySql(query, condition.params(), new TripResultSetHandler());
    }

    @Override
    public List<Trip> getAll() {
        return database
                .querySql(
                        // language=SQLite
                        """
                        SELECT t.*, r.*, r.name AS route_name
                        FROM trips t JOIN walking_routes r ON t.walking_route = r.route_id
                        """,
                        Map.of(),
                        new TripResultSetHandler());
    }

    @Override
    public @Nullable Trip getById(int id) {
        return database
                .querySql(
                        // language=SQLite
                        """
                        SELECT t.*, r.*, r.name AS route_name
                        FROM trips t JOIN walking_routes r ON t.walking_route = r.route_id
                        WHERE trip_id = :id
                        """,
                        Map.of("id", id),
                        new TripResultSetHandler())
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public TripBuilder create() {
        return new Builder();
    }

    @Override
    public void createAll(List<Trip> list) {
        throw new UnsupportedOperationException("Trips do not support mass creation!");
    }

    @Override
    public TripBuilder update(Trip trip) {
        return new Builder(trip);
    }

    @Override
    public void delete(List<Trip> list) {
        database.runBatchedSql(
                """
                    DELETE FROM trips WHERE trip_id = :id
                    """,
                list.stream()
                        .map(Trip::getId)
                        .map(id -> Map.of("id", (Object) id))
                        .collect(Collectors.toList())
        );
    }

    protected class Builder extends BaseBuilder<Trip> implements TripBuilder {

        @Nullable private Integer id;
        @Nullable private WalkingRoute destination;
        @Nullable private String tripName;
        @Nullable private LocalDate startDate;
        @Nullable private LocalDate endDate;
        @Nullable private String notes;
        @Nullable private Map<String, Boolean> gear;

        public Builder(Trip trip) {
            this.id = trip.getId();
            this.destination = trip.getDestination();
            this.tripName = trip.getTripName();
            this.startDate = trip.getStartDate();
            this.endDate = trip.getEndDate();
            this.notes = trip.getNotes();
            this.gear = trip.getGear();
        }

        public Builder() {}

        @Override
        public TripBuilder tripName(String name) {
            this.tripName = name;
            return this;
        }

        @Override
        public TripBuilder startDate(LocalDate startDate) {
            this.startDate = startDate;
            return this;
        }

        @Override
        public TripBuilder endDate(LocalDate endDate) {
            this.endDate = endDate;
            return this;
        }

        @Override
        public TripBuilder notes(String notes) {
            this.notes = notes;
            return this;
        }

        @Override
        public TripBuilder gear(Map<String, Boolean> gear) {
            this.gear = gear;
            return this;
        }

        @Override
        public TripBuilder destination(WalkingRoute destination) {
            this.destination = destination;
            return this;
        }

        @Override
        public Trip build() {

            if (destination == null)
                throw new IllegalArgumentException("Cannot build trip without destination");
            if (tripName == null)
                throw new IllegalArgumentException("Cannot build trip without trip name");
            if (startDate == null)
                throw new IllegalArgumentException("Cannot build trip without start date");
            if (endDate == null)
                throw new IllegalArgumentException("Cannot build trip without end date");

            // language=SQLite
            String sql =
                    """
                    INSERT OR REPLACE INTO trips (
                        trip_id, trip_name, gear_list, notes, start_date, end_date, walking_route
                    ) values (
                        :trip_id, :trip_name, :gear_list, :notes, :start_date, :end_date, :walking_route
                    )
                    """;

            Map<String, @Nullable Object> params = new HashMap<>();
            params.put("trip_id", id);
            params.put("trip_name", tripName);
            params.put("gear_list", JsonConverter.mapToJsonString(gear));
            params.put("notes", notes);
            params.put("start_date", startDate);
            params.put("end_date", endDate);
            params.put("walking_route", destination.getObjectId());

            int id = database.insertAndGetId(sql, params);

            return new Trip(id, tripName, startDate, endDate, notes, gear, destination);
        }
    }
}
