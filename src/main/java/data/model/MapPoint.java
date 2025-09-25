package data.model;

import java.net.URL;
import java.util.Objects;

public abstract class MapPoint {

    private final int objectId;
    private final String name;
    protected final String description;
    private final Point location;
    private final String webpage;
    private final URL thumbnail;
    private final String region;

    protected MapPoint(
            int objectId,
            String name,
            String description,
            Point location,
            String webpage,
            URL thumbnail,
            String region) {
        this.objectId = objectId;
        this.name = name;
        this.description = description;
        this.location = location;
        this.webpage = webpage;
        this.thumbnail = thumbnail;
        this.region = region;
    }

    public int getObjectId() {
        return objectId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Point getLocation() {
        return location;
    }

    public String getWebpage() {
        return webpage;
    }

    public URL getThumbnail() {
        return thumbnail;
    }

    public String getRegion() {
        return region;
    }

    public abstract String getMapIcon();

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof MapPoint mapPoint)) return false;

        return objectId == mapPoint.objectId
                && Objects.equals(name, mapPoint.name)
                && Objects.equals(description, mapPoint.description)
                && Objects.equals(location, mapPoint.location)
                && Objects.equals(webpage, mapPoint.webpage)
                && Objects.equals(thumbnail, mapPoint.thumbnail)
                && Objects.equals(region, mapPoint.region);
    }

    @Override
    public int hashCode() {
        return Objects.hash(objectId, name, description, location, webpage, thumbnail, region);
    }
}
