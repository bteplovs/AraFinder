package data.dao.builder;

import data.model.MapPoint;
import data.model.Trip;
import data.model.WalkingRoute;

import java.time.LocalDate;
import java.util.Map;

/** Builds and saves a {@link Trip} from provided parameters. */
public interface TripBuilder extends Builder<Trip> {
    TripBuilder tripName(String name);

    TripBuilder startDate(LocalDate startDate);

    TripBuilder endDate(LocalDate endDate);

    TripBuilder notes(String notes);

    TripBuilder gear(Map<String, Boolean> gear);

    TripBuilder destination(WalkingRoute destination);
}
