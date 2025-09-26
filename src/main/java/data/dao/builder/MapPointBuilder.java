package data.dao.builder;

import data.model.MapPoint;
import data.model.Point;
import java.net.URL;

public interface MapPointBuilder<T extends MapPoint> extends Builder<T> {
    MapPointBuilder<T> withName(String name);

    MapPointBuilder<T> withDescription(String description);

    MapPointBuilder<T> withLocation(Point location);

    MapPointBuilder<T> withWebpage(String webpage);

    MapPointBuilder<T> withThumbnail(URL thumbnail);

    MapPointBuilder<T> withRegion(String region);
}
