package data.model;

import java.net.URL;
import java.util.Objects;
import java.util.Set;

public class Hut extends MapPoint {

    private final boolean bookable;
    private final Set<String> facilities;

    public Hut(
            int objectId,
            String name,
            String description,
            Point location,
            String webpage,
            URL thumbnail,
            String region,
            boolean bookable,
            Set<String> facilities) {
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

    @Override
    public String toString() {
        return "Hut{"
                + "name="
                + getName()
                + ", bookable="
                + bookable
                + ", facilities="
                + facilities
                + ", description='"
                + description
                + '\''
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Hut hut)) return false;

        return super.equals(hut)
                && this.bookable == hut.bookable
                && Objects.equals(facilities, hut.facilities);
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + Boolean.hashCode(bookable);
        result = 31 * result + Objects.hashCode(facilities);
        return result;
    }
}
