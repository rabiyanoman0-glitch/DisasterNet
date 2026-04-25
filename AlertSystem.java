package engine;

import core.DisasterEvent;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Manages alerts: GUI popups + log callbacks.
 */
public class AlertSystem {

    private final List<String>           alertLog     = new ArrayList<>();
    private final List<Consumer<String>> subscribers  = new ArrayList<>();  // Observer pattern

    // ── Subscribe/notify ──────────────────────────────────────────────────────
    public void subscribe(Consumer<String> listener) {
        subscribers.add(listener);
    }

    private void notifyAll(String msg) {
        alertLog.add(msg);
        for (Consumer<String> s : subscribers) s.accept(msg);
    }

    // ── Main alert method ─────────────────────────────────────────────────────
    public void triggerAlert(DisasterEvent event, JFrame parent) {
        String msg = buildAlertMessage(event);
        notifyAll(msg);

        // Only popup for sev >= 3
        if (event.getSeverity() >= 3) {
            SwingUtilities.invokeLater(() -> showPopupAlert(event, parent));
        }
    }

    private String buildAlertMessage(DisasterEvent event) {
        return String.format("[ALERT][%s] %s %s at %s | Severity: %d (%s) | %s",
                event.getShortTime(), event.getTypeIcon(), event.getTypeName(),
                event.getLocation(), event.getSeverity(), event.getSeverityLabel(),
                getSeverityAdvice(event.getSeverity()));
    }

    private void showPopupAlert(DisasterEvent event, JFrame parent) {
        Color bgColor, borderColor, textColor;
        String title;

        switch (event.getSeverity()) {
            case 5:
                bgColor = new Color(180, 30, 30);   borderColor = new Color(220, 50, 50);
                textColor = Color.WHITE;             title = "!!! CRITICAL ALERT !!!";
                break;
            case 4:
                bgColor = new Color(180, 90, 0);    borderColor = new Color(220, 130, 0);
                textColor = Color.WHITE;             title = "!! SEVERE WARNING !!";
                break;
            default:
                bgColor = new Color(180, 140, 0);   borderColor = new Color(220, 190, 0);
                textColor = Color.WHITE;             title = "! DISASTER ALERT !";
        }

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 2),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)));

        // Icon + title row
        JLabel icon = new JLabel(event.getTypeIcon() + "  " + title);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 16));
        icon.setForeground(textColor);

        // Details
        JTextArea details = new JTextArea(
            "\nDisaster Type : " + event.getTypeName() +
            "\nLocation      : " + event.getLocation() +
            "\nSeverity      : " + event.getSeverity() + " — " + event.getSeverityLabel() +
            "\nIntensity     : " + String.format("%.1f", event.getIntensity()) +
            "\nTime          : " + event.getFormattedTime() +
            "\nResponders    : " + event.getRespondersString() +
            "\n\nAction        : " + getSeverityAdvice(event.getSeverity())
        );
        details.setFont(new Font("Monospaced", Font.PLAIN, 12));
        details.setBackground(bgColor);
        details.setForeground(textColor);
        details.setEditable(false);
        details.setBorder(null);

        // Public broadcast bar
        JLabel broadcast = new JLabel("  \uD83D\uDCE1  PUBLIC BROADCAST SENT — Emergency services notified.");
        broadcast.setFont(new Font("Segoe UI", Font.BOLD, 11));
        broadcast.setForeground(new Color(255, 255, 180));
        broadcast.setOpaque(true);
        broadcast.setBackground(new Color(0, 0, 0, 60));
        broadcast.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        panel.add(icon,      BorderLayout.NORTH);
        panel.add(details,   BorderLayout.CENTER);
        panel.add(broadcast, BorderLayout.SOUTH);

        JOptionPane optionPane = new JOptionPane(panel, JOptionPane.PLAIN_MESSAGE, JOptionPane.DEFAULT_OPTION);
        JDialog dialog = optionPane.createDialog(parent, "DisasterNet — Emergency Alert");
        dialog.setAlwaysOnTop(true);
        dialog.setModal(false);

        // Auto-close after 6 seconds
        Timer t = new Timer(6000, e -> dialog.dispose());
        t.setRepeats(false);
        t.start();

        dialog.setVisible(true);
    }

    private String getSeverityAdvice(int sev) {
        switch (sev) {
            case 1: return "Monitor situation. No evacuation needed.";
            case 2: return "Prepare response teams. Warn nearby areas.";
            case 3: return "Evacuate affected zone. Deploy rescue teams.";
            case 4: return "Mass evacuation ordered. All units on standby.";
            case 5: return "MAXIMUM RESPONSE. All units deployed. Evacuate immediately.";
            default: return "Assess situation.";
        }
    }

    public List<String> getAlertLog() { return alertLog; }

    // Simple utility for engine-level alerts (no popup)
    public void sendSystemMessage(String msg) {
        notifyAll("[SYSTEM] " + msg);
    }
}
