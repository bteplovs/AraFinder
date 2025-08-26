package data;

import java.net.URL;
import java.util.List;

public class Hut extends MapPoint {

    private final boolean bookable;
    private final List<String> facilities;
    private final String region;
    private final String place;

    protected Hut(int objectId, Point point, String name, String webpage, URL thumbnail, boolean bookable, List<String> facilities, String region, String place) {
        super(objectId, point, name, webpage, thumbnail);
        this.bookable = bookable;
        this.facilities = facilities;
        this.region = region;
        this.place = place;
    }

    public boolean isBookable() {
        return bookable;
    }

    public List<String> getFacilities() {
        return facilities;
    }

    public String getRegion() {
        return region;
    }

    public String getPlace() {
        return place;
    }

    @Override
    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
