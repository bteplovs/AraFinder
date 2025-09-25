package data.dao;

import data.model.Campsite;
import data.model.CulturalContent;
import data.model.Hut;
import data.model.MapPoint;
import data.model.WalkingRoute;
import java.util.Map;

public interface CulturalContentSpecification extends SqlSpecification<CulturalContent> {
    static CulturalContentSpecification of(MapPoint point) {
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
