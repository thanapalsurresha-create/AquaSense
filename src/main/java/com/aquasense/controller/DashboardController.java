package com.aquasense.controller;

import com.aquasense.dao.AlertDAO;
import com.aquasense.model.Alert;
import com.aquasense.view.AlertHistoryView;
import com.aquasense.view.DashboardView;
import com.aquasense.view.ReadingView;
import com.aquasense.view.ReportView;
import com.aquasense.view.UsageChartView;
import java.awt.Color;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

/**
 * Controls the Dashboard: gets the numbers and sends them to DashboardView.
 * DEMO VERSION: uses sample numbers. Later these come from ReadingDAO + the calculation classes.
 */
public class DashboardController {
    private static final double ALERT_THRESHOLD = 1.30; // 30% higher than last month

    private static final int DEMO_USER_ID = 2;          // "Demo Household" in aquasense.sql

    private final DashboardView view;
    private final String userName;
    private final int userId;
    private final AlertDAO alertDAO = new AlertDAO();

    /** Used after login: shows the dashboard for this user. */
    public DashboardController(DashboardView view, String userName, int userId) {
        this.view = view;
        this.userName = userName;
        this.userId = userId;
        addButtonActions();
        loadDashboard();
    }

    /** Used for testing without login: shows the demo household. */
    public DashboardController(DashboardView view, String userName) {
        this(view, userName, DEMO_USER_ID);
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
            saveAlertOncePerDay(projectedUsage, lastMonthUsage);
        } else {
            view.hideAlert();
        }

        showUsageChart();
    }

    /**
     * Saves the high-usage alert to the database (for Alert History),
     * but only once per day, so opening the dashboard again does not add duplicates.
     */
    private void saveAlertOncePerDay(double projectedUsage, double lastMonthUsage) {
        try {
            LocalDate today = LocalDate.now();
            for (Alert old : alertDAO.getAlertsByUser(userId)) {
                if (today.equals(old.getAlertDate())) {
                    return;   // already saved today
                }
            }
            String message = String.format("Projected %.1f m³ is much higher than last month (%.1f m³). "
                    + "Check for leaks or wastage.", projectedUsage, lastMonthUsage);
            alertDAO.addAlert(new Alert(0, userId, today, projectedUsage, lastMonthUsage, message));
        } catch (SQLException ex) {
            // Database not available: the alert banner still shows, it just isn't saved.
            System.err.println("Could not save alert: " + ex.getMessage());
        }
    }

    /** Builds the monthly usage bar chart and puts it on the dashboard. */
    private void showUsageChart() {
        // 1. The data: one bar per month (SAMPLE DATA, replace with real data later)
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        data.addValue(21.5, "Usage (m³)", "Jul");
        data.addValue(22.8, "Usage (m³)", "Aug");
        data.addValue(20.9, "Usage (m³)", "Sep");
        data.addValue(24.1, "Usage (m³)", "Oct");
        data.addValue(23.0, "Usage (m³)", "Nov");
        data.addValue(40.3, "Usage (m³)", "Dec*");

        // 2. Make the bar chart: title, x-axis label, y-axis label, data
        JFreeChart chart = ChartFactory.createBarChart(
                "Monthly Water Usage", "Month", "Usage (m³)", data);

        // 3. Make it look nice: white background, AquaSense blue bars
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(226, 232, 240));
        BarRenderer bars = (BarRenderer) plot.getRenderer();
        bars.setSeriesPaint(0, new Color(14, 116, 144));
        bars.setShadowVisible(false);
        bars.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());
        bars.setMaximumBarWidth(0.12);
        chart.removeLegend();

        // 4. Put the chart inside the empty box on the dashboard
        view.setChart(new ChartPanel(chart));
    }

    /** Connects the menu buttons to actions. */
    private void addButtonActions() {
        view.addDashboardListener(e -> loadDashboard());
        view.addReadingsListener(e -> {
            ReadingView readingView = new ReadingView();
            new ReadingController(readingView, userId);
            readingView.setVisible(true);
        });
        // Alert History -> list of saved high-usage alerts
        view.addAlertsListener(e -> {
            AlertHistoryView alertView = new AlertHistoryView();
            new AlertHistoryController(alertView, userId);
            alertView.setVisible(true);
        });
        // Usage Charts -> Wen's chart screen
        view.addChartsListener(e -> {
            UsageChartView chartView = new UsageChartView();
            new ChartController(chartView);
            chartView.setVisible(true);
        });

        // PDF Report -> Wen's report screen
        view.addReportListener(e -> {
            ReportView reportView = new ReportView();
            new ReportController(reportView);
            reportView.setVisible(true);
        });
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