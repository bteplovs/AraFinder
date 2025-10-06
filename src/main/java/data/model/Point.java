package data.model;

public record Point(double longitude, double latitude, double elevation) {

    // 2d constructor for types of data where significance of elevation is negligible
    public Point(double longitude, double latitude) {
        this(longitude, latitude, 0.0);
    }

    public double getLongitude() {
        return longitude();
    }

    public double getLatitude() {
        return latitude();
    }

    public double getElevation() {
        return elevation();
    }
}
