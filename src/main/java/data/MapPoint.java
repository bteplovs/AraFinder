package data;

import java.net.URL;

public abstract class MapPoint {

    private final int objectId;
    private final String name;
    protected final String description;
    private final Point location;
    private final String webpage;
    private final URL thumbnail;

    protected MapPoint(int objectId, String name, String description, Point location, String webpage, URL thumbnail) {
        this.objectId = objectId;
        this.name = name;
        this.description = description;
        this.location = location;
        this.webpage = webpage;
        this.thumbnail = thumbnail;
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

    public abstract String getMapIcon();
}
