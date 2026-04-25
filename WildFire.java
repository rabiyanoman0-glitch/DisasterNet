package core;

/**
 * WildFire disaster event.
 * intensity = spread rate in km² (0.1 – 10.0)
 */
public class WildFire extends DisasterEvent {

    private double spreadRate;

    public WildFire(String location, double spreadRate) {
        super(location, spreadRate);
        this.spreadRate = spreadRate;
    }

    @Override
    public void activate() {
        if      (spreadRate < 1.0) severity = 1;
        else if (spreadRate < 3.0) severity = 2;
        else if (spreadRate < 5.5) severity = 3;
        else if (spreadRate < 7.5) severity = 4;
        else                       severity = 5;

        assignedResponders.add("Fire Brigade");
        if (severity >= 3) assignedResponders.add("Rescue Team");
        if (severity >= 4) assignedResponders.add("Air Unit");
        if (severity >= 5) assignedResponders.add("Medical Unit");
    }

    @Override
    public String report() {
        return String.format(
            "WILDFIRE | ID:%s | Location:%s | SpreadRate:%.1f km² | Severity:%d (%s) | " +
            "Responders:[%s] | Time:%s | Status:%s",
            getId(), location, spreadRate, severity, getSeverityLabel(),
            getRespondersString(), getFormattedTime(), getStatus());
    }

    @Override public String getTypeIcon() { return "\uD83D\uDD25"; }  // 🔥
    @Override public String getTypeName() { return "WildFire"; }

    public double getSpreadRate() { return spreadRate; }
}
