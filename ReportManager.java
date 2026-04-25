package engine;

import core.DisasterEvent;
import system.VictimRegistry;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Handles incident report generation and file storage.
 * Demonstrates: File I/O, Exception Handling.
 */
public class ReportManager {

    private static final String REPORT_FILE = "DisasterNet_Report.txt";
    private final List<DisasterEvent> events = new ArrayList<>();

    // ── Event tracking ────────────────────────────────────────────────────────
    public void record(DisasterEvent event) {
        events.add(event);
        appendToFile(event.report());
    }

    // ── Individual event report ───────────────────────────────────────────────
    public String generateEventReport(DisasterEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append("┌─────────────────────────────────────────────────────────┐\n");
        sb.append("│            DISASTERNET — INCIDENT REPORT                │\n");
        sb.append("└─────────────────────────────────────────────────────────┘\n");
        sb.append("  Event ID    : ").append(event.getId()).append("\n");
        sb.append("  Type        : ").append(event.getTypeName()).append("\n");
        sb.append("  Location    : ").append(event.getLocation()).append("\n");
        sb.append("  Severity    : ").append(event.getSeverity())
          .append(" — ").append(event.getSeverityLabel()).append("\n");
        sb.append("  Intensity   : ").append(String.format("%.2f", event.getIntensity())).append("\n");
        sb.append("  Time        : ").append(event.getFormattedTime()).append("\n");
        sb.append("  Status      : ").append(event.getStatus()).append("\n");
        sb.append("  Responders  : ").append(event.getRespondersString()).append("\n");
        sb.append("─────────────────────────────────────────────────────────\n");
        sb.append("  Action      : ").append(getSeverityAction(event.getSeverity())).append("\n");
        sb.append("─────────────────────────────────────────────────────────\n");
        return sb.toString();
    }

    // ── Full summary report ───────────────────────────────────────────────────
    public String generateSummaryReport(VictimRegistry registry) {
        StringBuilder sb = new StringBuilder();
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        sb.append("╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║         DISASTERNET — FULL OPERATIONS SUMMARY           ║\n");
        sb.append("╚══════════════════════════════════════════════════════════╝\n");
        sb.append("  Generated   : ").append(time).append("\n");
        sb.append("  Total Events: ").append(events.size()).append("\n\n");

        // Count by type
        Map<String, Integer> byType = new LinkedHashMap<>();
        Map<Integer, Integer> bySev = new TreeMap<>();
        for (DisasterEvent e : events) {
            byType.merge(e.getTypeName(), 1, Integer::sum);
            bySev.merge(e.getSeverity(),   1, Integer::sum);
        }
        sb.append("  ── By Type ──\n");
        byType.forEach((t, c) -> sb.append(String.format("  %-15s : %d\n", t, c)));
        sb.append("\n  ── By Severity ──\n");
        bySev.forEach((s, c) -> sb.append(String.format("  Severity %-3d   : %d event(s)\n", s, c)));

        sb.append("\n  ── Victim Registry ──\n");
        sb.append("  Reported  : ").append(registry.totalReported()).append("\n");
        sb.append("  Rescued   : ").append(registry.totalRescued()).append("\n");
        sb.append("  Pending   : ").append(registry.totalPending()).append("\n");

        sb.append("\n══════════════════════════════════════════════════════════\n");
        sb.append("  ── All Incident Logs ──\n");
        for (DisasterEvent e : events) {
            sb.append("  • ").append(e.toString()).append("\n");
        }
        sb.append("══════════════════════════════════════════════════════════\n");
        return sb.toString();
    }

    // ── File I/O with exception handling ─────────────────────────────────────
    private void appendToFile(String line) {
        try (FileWriter fw = new FileWriter(REPORT_FILE, true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println(line);
        } catch (IOException ex) {
            System.err.println("[ReportManager] File write error: " + ex.getMessage());
        }
    }

    public boolean saveFullReport(String content) {
        String filename = "DisasterNet_Summary_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.print(content);
            System.out.println("[ReportManager] Report saved: " + filename);
            return true;
        } catch (IOException ex) {
            System.err.println("[ReportManager] Save failed: " + ex.getMessage());
            return false;
        }
    }

    private String getSeverityAction(int sev) {
        switch (sev) {
            case 1: return "Monitor. No immediate evacuation.";
            case 2: return "Alert nearby areas. Prepare response teams.";
            case 3: return "Evacuate affected zone. Deploy Rescue + Medical.";
            case 4: return "Mass evacuation. All ground units deployed.";
            case 5: return "MAXIMUM RESPONSE. All units. Immediate evacuation.";
            default: return "Assess situation.";
        }
    }

    public List<DisasterEvent> getEvents() { return events; }
}
