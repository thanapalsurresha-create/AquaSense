package com.aquasense.controller;

import com.aquasense.view.DashboardView;
import javax.swing.JOptionPane;

/**
 * Controls the Dashboard: gets the numbers and sends them to DashboardView.
 * DEMO VERSION: uses sample numbers. Later these come from ReadingDAO + the calculation classes.
 */
public class DashboardController {
    private static final double ALERT_THRESHOLD = 1.30; // 30% higher than last month

    private final DashboardView view;
    private final String userName;

    public DashboardController(DashboardView view, String userName) {
        this.view = view;
        this.userName = userName;
        addButtonActions();
        loadDashboard();
    }

    /** Fills the dashboard with values. */
    public void loadDashboard() {
        // ---- SAMPLE DATA (replace with real data later) ----
        double usageSoFar = 10.4;      // m3 used this month so far
        double billSoFar = 8.32;       // RM
        double projectedUsage = 40.3;  // m3 by month end
        double projectedBill = 45.48;  // RM
        double lastMonthUsage = 23.0;  // m3
        // -----------------------------------------------------

        double percentChange = (projectedUsage - lastMonthUsage) / lastMonthUsage * 100;

        view.setWelcomeName(userName);
        view.setUsageThisMonth(usageSoFar);
        view.setBillSoFar(billSoFar);
        view.setProjection(projectedUsage, projectedBill);
        view.setComparison(percentChange, lastMonthUsage);

        if (projectedUsage > lastMonthUsage * ALERT_THRESHOLD) {
            view.showAlert(String.format("High usage alert: projected %.1f m³ this month is much higher "
                    + "than last month (%.1f m³).<br>Please check for leaks or wastage.",
                    projectedUsage, lastMonthUsage));
        } else {
            view.hideAlert();
        }
    }

    /** Connects the menu buttons to actions. */
    private void addButtonActions() {
        view.addDashboardListener(e -> loadDashboard());
        view.addReadingsListener(e -> comingSoon("Meter Readings"));
        view.addAlertsListener(e -> comingSoon("Alert History"));
        view.addReportListener(e -> comingSoon("PDF Report"));
        view.addProfileListener(e -> comingSoon("Profile"));
        view.addLogoutListener(e -> {
            int choice = JOptionPane.showConfirmDialog(view, "Log out of AquaSense?",
                    "Logout", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                view.dispose();
            }
        });
    }

    private void comingSoon(String feature) {
        JOptionPane.showMessageDialog(view, feature + " - coming soon.");
    }
}
