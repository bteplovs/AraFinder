package model;

import java.time.LocalDate;
import java.util.List;

public class Trip {

    private String tripName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String notes;
    private List<String> gear;

    public Trip(String tripName, LocalDate startDate, LocalDate endDate, String notes, List<String> gear) {
        this.tripName = tripName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.notes = notes;
        this.gear = gear;
    }

    public String getTripName() { return tripName; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getNotes() { return notes; }
    public List<String> getGear() { return gear;}

    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setGear(List<String> gear) { this.gear = gear;}
}
