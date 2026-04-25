package engine;

import core.DisasterEvent;
import responder.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * Smart dispatch engine — assigns responders based on severity and type.
 * Demonstrates: Polymorphism (Responder list), Strategy-style dispatch.
 */
public class DispatchEngine {

    // Composition: owns responder units
    private final List<Responder> roster = new ArrayList<>();
    private final List<String>    dispatchLog = new ArrayList<>();
    private Consumer<String>      logCallback;

    public DispatchEngine(Consumer<String> logCallback) {
        this.logCallback = logCallback;
        initRoster();
    }

    private void initRoster() {
        roster.add(new RescueTeam  ("Alpha Rescue",    25));
        roster.add(new RescueTeam  ("Bravo Rescue",    20));
        roster.add(new MedicalUnit ("Medical-1",        8));
        roster.add(new MedicalUnit ("Medical-2",        6));
        roster.add(new FireBrigade ("FireBrigade-1",   10));
        roster.add(new FireBrigade ("FireBrigade-2",    8));
        roster.add(new AirUnit     ("AirUnit-Alpha",    4));
        roster.add(new AirUnit     ("AirUnit-Bravo",    3));
    }

    /**
     * Smart dispatch: reads the event's assigned responder list and
     * finds available matching units. Returns list of dispatch messages.
     */
    public List<String> dispatch(DisasterEvent event) {
        List<String>  messages        = new ArrayList<>();
        List<String>  needed          = event.getAssignedResponders();
        Set<String>   dispatchedTypes = new HashSet<>();

        log("[DISPATCH] Initiating dispatch for " + event.getId()
                + " — " + event.getTypeName() + " at " + event.getLocation());

        for (String neededType : needed) {
            Responder found = findAvailable(neededType);
            if (found != null) {
                String msg = found.respond(event);
                messages.add(msg);
                dispatchLog.add(msg);
                dispatchedTypes.add(neededType);
                log(msg);

                // Auto stand-down after simulated response time
                int delay = 15000 + event.getSeverity() * 5000;
                javax.swing.Timer t = new javax.swing.Timer(delay, e -> found.standDown());
                t.setRepeats(false);
                t.start();

            } else {
                String warn = "[DISPATCH] WARNING — No available " + neededType
                        + " for " + event.getLocation() + ". All units deployed.";
                messages.add(warn);
                dispatchLog.add(warn);
                log(warn);
            }
        }

        // Extra advisory for high severity
        if (event.getSeverity() >= 4 && !dispatchedTypes.contains("Air Unit")) {
            log("[DISPATCH] ADVISORY — Severity " + event.getSeverity()
                    + " detected. Consider requesting additional Air Unit support.");
        }

        return messages;
    }

    private Responder findAvailable(String unitType) {
        for (Responder r : roster) {
            if (r.isAvailable() && r.getUnit().equalsIgnoreCase(unitType)) return r;
        }
        return null;
    }

    private void log(String msg) {
        if (logCallback != null) logCallback.accept(msg);
    }

    public List<Responder> getRoster()      { return roster; }
    public List<String>    getDispatchLog() { return dispatchLog; }

    /** Returns a formatted roster summary string. */
    public String getRosterSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RESPONDER ROSTER ===\n");
        for (Responder r : roster) {
            sb.append(String.format("  %-20s [%-12s] %-10s | Dispatches: %d\n",
                    r.getName(), r.getUnit(),
                    r.isAvailable() ? "AVAILABLE" : "DEPLOYED",
                    r.getDispatchCount()));
        }
        return sb.toString();
    }
}
