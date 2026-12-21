package com.aquasense.controller;

import com.aquasense.dao.AlertDAO;
import com.aquasense.model.Alert;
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

    public AlertHistoryController(AlertHistoryView view, int userId) {
        this.view = view;
        this.userId = userId;
        view.addBackListener(e -> view.dispose());
        loadAlerts();
    }

    /** Loads this user's alerts (newest first) into the table. */
    public void loadAlerts() {
        view.clearAlerts();
        try {
            List<Alert> alerts = alertDAO.getAlertsByUser(userId);
            for (Alert alert : alerts) {
                double increase = 0;
                if (alert.getLastMonthUsage() > 0) {
                    increase = (alert.getProjectedUsage() - alert.getLastMonthUsage())
                            / alert.getLastMonthUsage() * 100;
                }
                view.addAlertRow(alert.getAlertDate().toString(), alert.getProjectedUsage(),
                        alert.getLastMonthUsage(), increase, alert.getMessage());
            }
            if (alerts.isEmpty()) {
                view.setCountText("No high-usage alerts yet. Good job saving water!");
            } else {
                view.setCountText(alerts.size() + " alert(s) found, newest first.");
            }
        } catch (SQLException ex) {
            view.setCountText("Could not load alerts.");
            view.showError("Could not load alerts from the database.\n"
                    + "Please make sure MySQL (XAMPP) is running.\n\n" + ex.getMessage());
        }
    }
}
