package data.dao;

import data.model.MapPoint;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public interface MapPointSpecification<T extends MapPoint> extends SqlSpecification<T> {

    // This doesn't override the method in SqlSpecification for wacky type overloading reasons
    // It needs to be copied because you can't cast SqlSpecification to MapPointSpecification
    // despite the content being the same
    default MapPointSpecification<T> and(MapPointSpecification<T> other) {
        return table -> {
            SqlCondition a = MapPointSpecification.this.toSql(table);
            SqlCondition b = other.toSql(table);
            return new SqlCondition(
                    a.text() + " AND " + b.text(),
                    Stream.of(a.paramSet(), b.paramSet())
                            .flatMap(Collection::stream)
                            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
        };
    }

    static <T extends MapPoint> MapPointSpecification<T> name(String name) {
        return _t -> new SqlCondition("LOWER(name) LIKE :name_like", Map.of("name_like", name));
    }

    static <T extends MapPoint> MapPointSpecification<T> region(Set<String> region) {
        return _t -> new SqlCondition("LOWER(region) IN (:regions)", Map.of("regions", region));
    }

    static <T extends MapPoint> MapPointSpecification<T> facilities(Set<String> facilities) {
        return table ->
                new SqlCondition(
                        "EXISTS (SELECT 1 from json_each("
                                + table
                                + ".facilities) __v WHERE LOWER(__v.value) IN (:facilities)",
                        Map.of("facilities", facilities));
    }

    static <T extends MapPoint> MapPointSpecification<T> activities(Set<String> activities) {
        return table ->
                new SqlCondition(
                        "EXISTS (SELECT 1 FROM json_each("
                                + table
                                + ".activities) __v WHERE LOWER(__v.value) IN (:activities))",
                        Map.of("activities", activities));
    }

    static <T extends MapPoint> MapPointSpecification<T> accessBy(Set<String> access) {
        return table ->
                new SqlCondition(
                        "EXISTS (SELECT 1 FROM json_each("
                                + table
                                + ".accessible_vehicles) __v WHERE LOWER(__v.value) IN (:accessibleVehicles))",
                        Map.of("accessibleVehicles", access));
    }

    static <T extends MapPoint> MapPointSpecification<T> alwaysTrue() {
        return _t -> SqlCondition.TRUE;
    }
}
