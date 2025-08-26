package data;

import java.net.URL;
import java.util.List;

public class Campsite extends MapPoint {

    private final List<String> accessibleVehicles;
    private final String place;
    private final String region;

    protected Campsite(int objectId, Point point, String name, String webpage, URL thumbnail, List<String> accessibleVehicles, String place, String region) {
        super(objectId, point, name, webpage, thumbnail);
        this.accessibleVehicles = accessibleVehicles;
        this.place = place;
        this.region = region;
    }

    public List<String> getAccessibleVehicles() {
        return accessibleVehicles;
    }

    public String getPlace() {
        return place;
    }

    public String getRegion() {
        return region;
    }

    @Override
    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
