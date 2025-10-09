package data.dao.builder;

import data.model.CulturalContent;
import data.model.MapPoint;

/**
 * Builds and saves {@link CulturalContent} from provided parameters.
 * Note that point is required to save CulturalContent even though
 * it does not exist as a member of CulturalContent itself
 */
public interface CulturalContentBuilder extends Builder<CulturalContent> {
    CulturalContentBuilder image(String image);

    CulturalContentBuilder info(String info);

    CulturalContentBuilder maoriInfo(String maoriInfo);

    CulturalContentBuilder url(String url);

    CulturalContentBuilder point(MapPoint point);
}
