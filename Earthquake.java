package core;

/**
 * Earthquake disaster event.
 * intensity = Richter magnitude (0.1 – 10.0)
 */
public class Earthquake extends DisasterEvent {

    private double magnitude;

    public Earthquake(String location, double magnitude) {
        super(location, magnitude);
        this.magnitude = magnitude;
    }

    @Override
    public void activate() {
        // Severity logic based on Richter scale
        if      (magnitude < 3.0) severity = 1;
        else if (magnitude < 5.0) severity = 2;
        else if (magnitude < 6.5) severity = 3;
        else if (magnitude < 8.0) severity = 4;
        else                      severity = 5;

        // Auto-assign default responders
        assignedResponders.add("Rescue Team");
        if (severity >= 3) assignedResponders.add("Medical Unit");
        if (severity >= 4) assignedResponders.add("Air Unit");
        if (severity >= 5) assignedResponders.add("Fire Brigade");
    }

    @Override
    public String report() {
        return String.format(
            "EARTHQUAKE | ID:%s | Location:%s | Magnitude:%.1f | Severity:%d (%s) | " +
            "Responders:[%s] | Time:%s | Status:%s",
            getId(), location, magnitude, severity, getSeverityLabel(),
            getRespondersString(), getFormattedTime(), getStatus());
    }

    @Override public String getTypeIcon() { return "\u26A1"; }  // ⚡
    @Override public String getTypeName() { return "Earthquake"; }

    public double getMagnitude() { return magnitude; }
}
