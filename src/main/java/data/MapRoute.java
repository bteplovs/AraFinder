package data;

import java.net.URL;
import java.util.List;

public abstract class MapRoute extends MapPoint {
    protected final List<Point> route;

    protected MapRoute(int objectId, Point point, String name, String webpage, URL thumbnail, List<Point> route) {
        super(objectId, point, name, webpage, thumbnail);
        this.route = route;
    }

    public List<Point> getRoute() {
        return route;
    }
}
