package data.model;

import java.net.URL;
import java.util.Objects;

public abstract class MapRoute extends MapPoint {

    /**
     * A stringified GeoJson holding the line(s) making up this route and with some additional information, ready for passing to a GeoJson renderer.
     */
    protected transient final String route;
    /**
     * The length of the walking route, in metres.
     */
    private final int length;

    protected MapRoute(int objectId, String name, String description, Point location, String webpage, URL thumbnail, String region, String route, int length) {
        super(objectId, name, description, location, webpage, thumbnail, region);
        this.route = route;
        this.length = length;
    }

    /**
     * @return The path of this route as a stringified GeoJson object with additional information attached, ready for rendering.
     */
    public String getRoute() {
        return route;
    }

    /**
     * @return The length of this route, in metres.
     */
    public int getLength() {
        return length;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof MapRoute mapRoute)) return false;
        return super.equals(mapRoute) && length == mapRoute.length;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), length);
    }
}
