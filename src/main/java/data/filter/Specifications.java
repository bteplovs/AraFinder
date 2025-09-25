package data.filter;

import data.dao.SqlCondition;
import data.model.Campsite;
import data.model.CulturalContent;
import data.model.Difficulty;
import data.model.Hut;
import data.model.MapPoint;
import data.model.MapRoute;
import data.model.WalkingRoute;
import java.util.Map;
import java.util.Set;

/**
 * A class holding all 'implementations' of {@link SqlSpecification}. Package private as these are implementation details.
 * Implementations of these are lambdas to avoid class boilerplate.
 * All user of the API can obtain full functionality using the exposed builders for the specific types.
 * @see SqlSpecification
 */
class Specifications {

    static <T extends MapPoint> SqlSpecification<T> alwaysTrue() {
        return _t -> SqlCondition.TRUE;
    }

    static <T extends MapPoint> SqlSpecification<T> name(String name) {
        return _t ->
                new SqlCondition(
                        "LOWER(name) LIKE :name_like", Map.of("name_like", '%' + name + '%'));
    }

    static <T extends MapPoint> SqlSpecification<T> region(Set<String> region) {
        return _t -> new SqlCondition("LOWER(region) IN (:regions)", Map.of("regions", region));
    }

    static <T extends MapPoint> SqlSpecification<T> facilities(Set<String> facilities) {
        return table ->
                new SqlCondition(
                        // language=SQLite
                        "EXISTS (SELECT 1 from json_each("
                                + table
                                + ".`facilities`) __v WHERE LOWER(__v.value) IN (:facilities))",
                        Map.of("facilities", facilities));
    }

    static <T extends MapPoint> SqlSpecification<T> activities(Set<String> activities) {
        return table ->
                new SqlCondition(
                        // language=SQLite
                        "EXISTS (SELECT 1 FROM json_each("
                                + table
                                + ".activities) __v WHERE LOWER(__v.value) IN (:activities))",
                        Map.of("activities", activities));
    }

    static SqlSpecification<Campsite> accessBy(Set<String> access) {
        return table ->
                new SqlCondition(
                        // language=SQLite
                        "EXISTS (SELECT 1 FROM json_each("
                                + table
                                + ".accessible_vehicles) __v WHERE LOWER(__v.value) IN (:accessibleVehicles))",
                        Map.of("accessibleVehicles", access));
    }

    static <T extends MapRoute> SqlSpecification<T> minDistance(double length) {
        return _t -> new SqlCondition("length >= :minLength", Map.of("minLength", length));
    }

    static <T extends MapRoute> SqlSpecification<T> maxDistance(double length) {
        return _t -> new SqlCondition("length <= :maxLength", Map.of("maxLength", length));
    }

    static <T extends MapRoute> SqlSpecification<T> difficulties(Set<Difficulty> difficulties) {
        return _t ->
                new SqlCondition(
                        "difficulty IN (:difficulties)", Map.of("difficulties", difficulties));
    }

    static SqlSpecification<CulturalContent> culturalContentOf(MapPoint point) {
        Map<String, Object> param = Map.of("objectId", point.getObjectId());
        return _t ->
                new SqlCondition(
                        switch (point) {
                            case WalkingRoute _r -> "walking_route = :objectId";
                            case Campsite _c -> "campsite = :objectId";
                            case Hut _h -> "hut = :objectId";
                            default ->
                                    throw new IllegalStateException(
                                            "Unexpected subclass of MapPoint: "
                                                    + point.getClass()
                                                    + "; Object: "
                                                    + point);
                        },
                        param);
    }
}
