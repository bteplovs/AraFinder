package data;

public class Campsite extends MapPoint {
    public Campsite(Point point) {
        super(point);
    }

    public Campsite(Double longitude, Double latitude) {
        super(longitude, latitude);
    }

    @Override
    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
