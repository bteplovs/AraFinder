package data.model;

import java.net.URL;
import java.util.Objects;
import java.util.Set;

public class Campsite extends MapPoint {

    private final boolean bookable;
    private final Set<String> facilities;
    private final String category;
    private final Set<String> activities;
    private final Set<String> accessibleVehicles;

    public Campsite(
            int objectId,
            String name,
            String description,
            Point location,
            String webpage,
            URL thumbnail,
            String region,
            boolean bookable,
            Set<String> facilities,
            String category,
            Set<String> activities,
            Set<String> accessibleVehicles) {
        super(objectId, name, description, location, webpage, thumbnail, region);
        this.bookable = bookable;
        this.facilities = facilities;
        this.category = category;
        this.activities = activities;
        this.accessibleVehicles = accessibleVehicles;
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

    public Set<String> getAccessibleVehicles() {
        return accessibleVehicles;
    }

    @Override
    public String getMapIcon() {
        return "icon/campsite.png";
    }

    @Override
    public String toString() {
        return "Campsite{"
                + "name="
                + getName()
                + ", bookable="
                + bookable
                + ", facilities="
                + facilities
                + ", category='"
                + category
                + '\''
                + ", activities="
                + activities
                + ", accessibleVehicles="
                + accessibleVehicles
                + ", description='"
                + description
                + '\''
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Campsite campsite)) return false;
        return super.equals(campsite)
                && bookable == campsite.bookable
                && Objects.equals(facilities, campsite.facilities)
                && Objects.equals(category, campsite.category)
                && Objects.equals(activities, campsite.activities)
                && Objects.equals(accessibleVehicles, campsite.accessibleVehicles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                super.hashCode(), bookable, facilities, category, activities, accessibleVehicles);
    }
}
