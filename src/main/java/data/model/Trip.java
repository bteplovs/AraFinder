package data.model;

import java.time.LocalDate;
import java.util.Map;

public class Trip {
    private int id;
    WalkingRoute destination;
    private String tripName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String notes;
    private Map<GearItem, Boolean> gear;

    public Trip(
            int id,
            String tripName,
            LocalDate startDate,
            LocalDate endDate,
            String notes,
            Map<GearItem, Boolean> gear,
            WalkingRoute destination) {
        this.id = id;
        this.tripName = tripName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.notes = notes;
        this.gear = gear;
        this.destination = destination;
    }

    public int getId() {
        return id;
    }

    public String getTripName() {
        return tripName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getNotes() {
        return notes;
    }

    public Map<GearItem, Boolean> getGear() {
        return gear;
    }

    public WalkingRoute getDestination() {
        return destination;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTripName(String tripName) {
        this.tripName = tripName;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setGear(Map<GearItem, Boolean> gear) {
        this.gear = gear;
    }

    public void setDestination(WalkingRoute destination) {
        this.destination = destination;
    }

    @Override
    public String toString() {
        return String.format(
                "Trip{id=%d, name='%s', start=%s, end=%s}", id, tripName, startDate, endDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Trip trip)) return false;
        return id == trip.id;
    }
}
