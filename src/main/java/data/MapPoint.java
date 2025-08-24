package data;

public abstract class MapPoint {

    private final Point point;

    public MapPoint(Point point) {
        this.point = point;
    }

    public MapPoint(double longitude, double latitude) {
        this.point = new Point(longitude, latitude);
    }

    public Point getPoint() {
        return point;
    }

    public abstract String getMapIcon();
}
