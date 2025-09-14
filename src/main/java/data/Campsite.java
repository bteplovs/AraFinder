package data;

import java.net.URL;
import java.util.Set;

public class Campsite extends MapPoint {

    private final String place;
    private final String region;
    private final boolean bookable;
    private final Set<String> facilities; 
    private final String category;
    private final Set<String> activities; 
    private final Set<String> accessibleVehicles;

    protected Campsite(int objectId, String name, String description, Point location, String webpage, URL thumbnail, String place, String region, boolean bookable, Set<String> facilities, String category, Set<String> activities, Set<String> accessibleVehicles) {
        super(objectId, name, description, location, webpage, thumbnail);
        this.place = place;
        this.region = region;
        this.bookable = bookable;
        this.facilities = facilities;
        this.category = category;
        this.activities = activities;
        this.accessibleVehicles = accessibleVehicles;
    }

    protected Campsite(int objectId, String name, String description, Double longitude,Double latitude, String webpage, URL thumbnail, String place, String region, boolean bookable, Set<String> facilities, String category, Set<String> activities, Set<String> accessibleVehicles) {
        super(objectId, name, description, new Point(longitude,latitude), webpage, thumbnail);
        this.place = place;
        this.region = region;
        this.bookable = bookable;
        this.facilities = facilities;
        this.category = category;
        this.activities = activities;
        this.accessibleVehicles = accessibleVehicles;
    }


    public String getPlace() {
        return place;
    }

    public String getRegion() {
        return region;
    }

    public boolean isBookable() {
        return bookable;
    }

    public Set<String> getFacilities() {
        return facilities;
    }

    public String getCategory() {
        return category;
    }

    public Set<String> getActivities() {
        return activities;
    }

    public Set<String > getAccessibleVehicles() {
        return accessibleVehicles;
    }

    @Override
    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
