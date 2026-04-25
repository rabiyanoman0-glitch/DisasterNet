package core;

/**
 * Cyclone disaster event.
 * intensity = wind speed in km/h (10 – 300)
 */
public class Cyclone extends DisasterEvent {

    private double windSpeed;

    public Cyclone(String location, double windSpeed) {
        super(location, windSpeed);
        this.windSpeed = windSpeed;
    }

    @Override
    public void activate() {
        if      (windSpeed < 60)  severity = 1;
        else if (windSpeed < 100) severity = 2;
        else if (windSpeed < 150) severity = 3;
        else if (windSpeed < 220) severity = 4;
        else                      severity = 5;

        assignedResponders.add("Rescue Team");
        assignedResponders.add("Medical Unit");
        if (severity >= 3) assignedResponders.add("Air Unit");
        if (severity >= 4) assignedResponders.add("Fire Brigade");
    }

    @Override
    public String report() {
        return String.format(
            "CYCLONE | ID:%s | Location:%s | WindSpeed:%.0f km/h | Severity:%d (%s) | " +
            "Responders:[%s] | Time:%s | Status:%s",
            getId(), location, windSpeed, severity, getSeverityLabel(),
            getRespondersString(), getFormattedTime(), getStatus());
    }

    @Override public String getTypeIcon() { return "\uD83C\uDF00"; }  // 🌀
    @Override public String getTypeName() { return "Cyclone"; }

    public double getWindSpeed() { return windSpeed; }
}
