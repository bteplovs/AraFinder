package data;

import java.net.URL;
import java.util.Set;

public class Hut extends MapPoint {

    private final String region;
    private final String place;
    private final boolean bookable;
    private final Set<String> facilities;

    public Hut(int objectId, String name, String description, Point location, String webpage, URL thumbnail, String region, String place, boolean bookable, Set<String> facilities) {
        super(objectId, name, description, location, webpage, thumbnail, region);
        this.region = region;
        this.place = place;
        this.bookable = bookable;
        this.facilities = facilities;
    }


    public String getRegion() {
        return region;
    }

    public String getPlace() {
        return place;
    }

    public boolean isBookable() {
        return bookable;
    }

    public Set<String> getFacilities() {
        return facilities;
    }

    @Override
    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
