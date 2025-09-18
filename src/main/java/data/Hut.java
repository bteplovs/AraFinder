package data;

import java.net.URL;
import java.util.Set;

public class Hut extends MapPoint {

    private final boolean bookable;
    private final Set<String> facilities;

    public Hut(int objectId, String name, String description, Point location, String webpage, URL thumbnail, String region, boolean bookable, Set<String> facilities) {
        super(objectId, name, description, location, webpage, thumbnail, region);
        this.bookable = bookable;
        this.facilities = facilities;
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
