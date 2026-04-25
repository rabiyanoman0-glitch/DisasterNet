package core;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for all disaster events.
 * OOP: Abstraction, Encapsulation, Template for inheritance.
 */
public abstract class DisasterEvent {

    private   final String        id;
    protected       String        location;
    protected       int           severity;   // 1=Low  2=Moderate  3=High  4=Severe  5=Critical
    private   final LocalDateTime timestamp;
    protected       double        intensity;
    protected       List<String>  assignedResponders = new ArrayList<>();
    private         String        status = "ACTIVE";

    private static int counter = 1;

    protected DisasterEvent(String location, double intensity) {
        this.id        = String.format("EVT-%04d", counter++);
        this.location  = location;
        this.intensity = intensity;
        this.timestamp = LocalDateTime.now();
    }

    // ── Abstract (polymorphic) ────────────────────────────────────────────────
    public abstract void   activate();
    public abstract String report();
    public abstract String getTypeIcon();
    public abstract String getTypeName();

    // ── Concrete helpers ──────────────────────────────────────────────────────
    public String getSeverityLabel() {
        switch (severity) {
            case 1:  return "LOW";
            case 2:  return "MODERATE";
            case 3:  return "HIGH";
            case 4:  return "SEVERE";
            case 5:  return "CRITICAL";
            default: return "UNKNOWN";
        }
    }

    public String getFormattedTime() {
        return timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getShortTime() {
        return timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public void addResponder(String r) {
        if (!assignedResponders.contains(r)) assignedResponders.add(r);
    }

    public String getRespondersString() {
        return assignedResponders.isEmpty() ? "None" : String.join(", ", assignedResponders);
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String         getId()                 { return id; }
    public String         getLocation()           { return location; }
    public int            getSeverity()           { return severity; }
    public LocalDateTime  getTimestamp()          { return timestamp; }
    public double         getIntensity()          { return intensity; }
    public List<String>   getAssignedResponders() { return assignedResponders; }
    public String         getStatus()             { return status; }
    public void           setStatus(String s)     { this.status = s; }

    @Override
    public String toString() {
        return String.format("[%s] %s at %s | Sev:%d (%s) | %s",
                id, getTypeName(), location, severity, getSeverityLabel(), getShortTime());
    }
}
