package data.model;

public record Point(double longitude, double latitude, double elevation) {

    public double getLongitude() {
        return longitude();
    }

    public double getLatitude() {
        return latitude();
    }

    public double getElevation() { return elevation(); }
}
