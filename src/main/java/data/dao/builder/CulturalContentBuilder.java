package data.dao.builder;

import data.model.CulturalContent;
import data.model.MapPoint;

public interface CulturalContentBuilder extends Builder<CulturalContent> {
    CulturalContentBuilder image(String image);

    CulturalContentBuilder info(String info);

    CulturalContentBuilder url(String url);

    CulturalContentBuilder point(MapPoint point);
}
