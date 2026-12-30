package com.aquasense.controller;

import com.aquasense.dao.AlertDAO;
import com.aquasense.dao.ReadingDAO;
import com.aquasense.model.Alert;
import com.aquasense.model.MeterReading;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import com.aquasense.view.AlertHistoryView;
import java.sql.SQLException;
import java.util.List;

/**
 * Controls the Alert History screen: reads the user's alerts from the database
 * (through AlertDAO) and shows them in AlertHistoryView.
 */
public class AlertHistoryController {
    private final AlertHistoryView view;
    private final int userId;
    private final AlertDAO alertDAO = new AlertDAO();
    private final ReadingDAO readingDAO = new ReadingDAO();
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    public AlertHistoryController(AlertHistoryView view, int userId) {
        this.view = view;
        this.userId = userId;
        view.addBackListener(e -> view.dispose());
        loadAlerts();
    }

    /**
     * The meter reading that caused the alert: the latest reading entered
     * in the same month, on or before the alert date.
     */
    private String readingBehind(Alert alert, List<MeterReading> readings) {
        // new alerts say which reading they were based on
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("Based on your reading on (.+?)\\.$").matcher(alert.getMessage());
        if (m.find()) {
            return m.group(1);
        }
        MeterReading latest = null;
        for (MeterReading r : readings) {
            boolean sameMonth = r.getReadingDate().getYear() == alert.getAlertDate().getYear()
                    && r.getReadingDate().getMonth() == alert.getAlertDate().getMonth();
            if (sameMonth && !r.getReadingDate().isAfter(alert.getAlertDate())
                    && (latest == null || r.getReadingDate().isAfter(latest.getReadingDate()))) {
                latest = r;
            }
        }
        if (latest == null) {
            return "-";
        }
        return String.format("%s (%.0f m³)", latest.getReadingDate().format(DATE), latest.getReadingValue());
    }

    /** Loads this user's alerts (newest first) into the table. */
    public void loadAlerts() {
        view.clearAlerts();
        try {
            List<Alert> alerts = alertDAO.getAlertsByUser(userId);
            List<MeterReading> readings = readingDAO.getAllReadings(userId);
            for (Alert alert : alerts) {
                double increase = 0;
                if (alert.getLastMonthUsage() > 0) {
                    increase = (alert.getProjectedUsage() - alert.getLastMonthUsage())
                            / alert.getLastMonthUsage() * 100;
                }
                view.addAlertRow(alert.getAlertDate().format(DATE),
                        alert.getAlertDate().format(MONTH),
                        readingBehind(alert, readings),
                        alert.getProjectedUsage(), alert.getLastMonthUsage(), increase, alert.getMessage());
            }
            if (alerts.isEmpty()) {
                view.setCountText("No high-usage alerts yet. Good job saving water!");
            } else {
                view.setCountText(alerts.size() + " alert(s) found, newest first. "
                        + "An alert is saved when your projected usage is more than 30% above last month.");
            }
        } catch (SQLException ex) {
            view.setCountText("Could not load alerts.");
            view.showError("Could not load alerts from the database.\n"
                    + "Please make sure MySQL (XAMPP) is running.\n\n" + ex.getMessage());
        }
    }
}
