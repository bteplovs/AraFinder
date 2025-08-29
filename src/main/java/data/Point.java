package data;

public class Point {

    private final double longitude;
    private final double latitude;

    public Point(double longitude, double latitude) {
        this.longitude = longitude;
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    @Override
    public String toString() {
        return "Point [longitude=" + longitude + ", latitude=" + latitude + "]";
    }
}
