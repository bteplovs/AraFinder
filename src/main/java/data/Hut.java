package data;

public class Hut extends MapPoint {
    public Hut(Point point) {
        super(point);
    }

    public Hut(Double longitude, Double latitude) {
        super(longitude, latitude);
    }

    @Override
    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
