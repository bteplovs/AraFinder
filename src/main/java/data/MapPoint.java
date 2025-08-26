package data;

import java.net.URL;

public abstract class MapPoint {

    private final int objectId;
    private final Point point;
    private final String name;
    private final String webpage;
    private final URL thumbnail;

    protected MapPoint(int objectId, Point point, String name, String webpage, URL thumbnail) {
        this.objectId = objectId;
        this.point = point;
        this.name = name;
        this.webpage = webpage;
        this.thumbnail = thumbnail;
    }

    public int getObjectId() {
        return objectId;
    }

    public Point getPoint() {
        return point;
    }

    public String getName() {
        return name;
    }

    public String getWebpage() {
        return webpage;
    }

    public URL getThumbnail() {
        return thumbnail;
    }

    public abstract String getMapIcon();
}
