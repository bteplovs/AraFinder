package data;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashMap;
import java.util.List;

public class Trip {
    private int id;
    MapPoint destination;
    private final float lat;
    private final float lon;
    private String tripName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String notes;
    private HashMap<String, Boolean> gear;

    public Trip(String tripName, LocalDate startDate, LocalDate endDate, String notes, HashMap<String, Boolean> gear, float lat, float lon, MapPoint destination) {
        this.id = -1;
        this.tripName = tripName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.notes = notes;
        this.gear = gear;
        this.lat = lat;
        this.lon = lon;
        this.destination = destination;
    }

    public Trip(int id, String tripName, LocalDate startDate, LocalDate endDate, String notes, HashMap<String, Boolean> gear, float lat, float lon, MapPoint destination) {
        this.id = id;
        this.tripName = tripName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.notes = notes;
        this.gear = gear;
        this.lat = lat;
        this.lon = lon;
        this.destination = destination;
    }

    public int getId() { return id; }
    public String getTripName() { return tripName; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getNotes() { return notes; }
    public HashMap<String, Boolean> getGear() { return gear;}
    public float getLat() { return lat; }
    public float getLon() { return lon; }
    public MapPoint getDestination() { return destination; }

    public void setId(int id) { this.id = id; }
    public void setTripName(String tripName) { this.tripName = tripName; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setGear(HashMap<String, Boolean> gear) { this.gear = gear;}

    @Override
    public String toString() {
        return String.format("Trip{id=%d, name='%s', start=%s, end=%s, lat=%.2f, lon=%.2f}",
                id, tripName, startDate, endDate, lat, lon);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Trip trip)) return false;
        return id == trip.id;
    }
}
