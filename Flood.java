package core;

/**
 * Flood disaster event.
 * intensity = water level in metres (0.1 – 10.0)
 */
public class Flood extends DisasterEvent {

    private double waterLevel;

    public Flood(String location, double waterLevel) {
        super(location, waterLevel);
        this.waterLevel = waterLevel;
    }

    @Override
    public void activate() {
        if      (waterLevel < 1.0) severity = 1;
        else if (waterLevel < 2.5) severity = 2;
        else if (waterLevel < 4.5) severity = 3;
        else if (waterLevel < 7.0) severity = 4;
        else                       severity = 5;

        assignedResponders.add("Rescue Team");
        if (severity >= 2) assignedResponders.add("Medical Unit");
        if (severity >= 4) assignedResponders.add("Air Unit");
        if (severity >= 5) assignedResponders.add("Marine Unit");
    }

    @Override
    public String report() {
        return String.format(
            "FLOOD | ID:%s | Location:%s | WaterLevel:%.1fm | Severity:%d (%s) | " +
            "Responders:[%s] | Time:%s | Status:%s",
            getId(), location, waterLevel, severity, getSeverityLabel(),
            getRespondersString(), getFormattedTime(), getStatus());
    }

    @Override public String getTypeIcon() { return "\uD83D\uDCA7"; }  // 💧
    @Override public String getTypeName() { return "Flood"; }

    public double getWaterLevel() { return waterLevel; }
}
