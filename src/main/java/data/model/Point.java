package data.model;

public record Point(double longitude, double latitude) {
    public double getLongitude() {
        return longitude();
    }

    public double getLatitude() {
        return latitude();
    }
}
