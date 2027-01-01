package com.aquasense.controller;

import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.JOptionPane;

import org.jfree.chart.JFreeChart;

import com.aquasense.dao.ReadingDAO;
import com.aquasense.model.MeterReading;
import com.aquasense.util.ChartGenerator;
import com.aquasense.util.UsageAnalyzer;
import com.aquasense.view.UsageChartView;

public class ChartController {

    private static final int DEMO_USER_ID = 2;   // "Demo Household" in aquasense.sql
    private static final DateTimeFormatter MONTH_LABEL =
        DateTimeFormatter.ofPattern("MMM yy", Locale.ENGLISH);

    private final UsageChartView view;

    private final int userId;

    private final ReadingDAO readingDAO = new ReadingDAO();

    private Map<String, Double> monthlyUsage = new LinkedHashMap<>();

    private String currentChartType = "Line";

    // kept so the summary cards can use the same numbers as the Dashboard
    private List<MeterReading> readings = new java.util.ArrayList<>();
    private Map<YearMonth, Double> usageByMonth = new LinkedHashMap<>();
    private double baseline = 0;

    public ChartController(UsageChartView view, int userId) {

        this.view = view;
        this.userId = userId;

        loadUsageData();
        initializeListeners();
        updateStatistics();
        displayChart();
    }

    // Used for testing without login: shows the demo household
    public ChartController(UsageChartView view) {
        this(view, DEMO_USER_ID);
    }

    // Monthly water usage from the user's meter readings (MySQL)
    private void loadUsageData() {

        monthlyUsage = new LinkedHashMap<>();

        try {
            readings = readingDAO.getAllReadings(userId);

            Map<YearMonth, Double> usage =
                UsageAnalyzer.monthlyUsage(readings);
            usageByMonth = usage;

            com.aquasense.model.User user = new com.aquasense.dao.UserDAO().findById(userId);
            baseline = (user != null) ? user.getBaselineUsage() : 0;

            for (Map.Entry<YearMonth, Double> entry
                    : usage.entrySet()) {

                monthlyUsage.put(
                    entry.getKey().format(MONTH_LABEL),
                    entry.getValue()
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                view,
                "Could not load usage data.\n" +
                "Please make sure MySQL (XAMPP) is running.\n\n" +
                e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Initialize button events
    private void initializeListeners() {

        view.getBtnLineChart().addActionListener(e -> {

            currentChartType = "Line";

            displayChart();
        });

        view.getBtnBarChart().addActionListener(e -> {

            currentChartType = "Bar";

            displayChart();
        });

        view.getCmbPeriod().addActionListener(e -> {

            displayChart();
        });

        view.getBtnRefresh().addActionListener(e -> {

            loadUsageData();
            updateStatistics();
            displayChart();
        });

        view.getBtnBack().addActionListener(e -> {

            view.dispose();
        });
    }

    // Get selected period
    private int getSelectedMonths() {

        String period =
            view.getCmbPeriod()
                .getSelectedItem()
                .toString();

        switch (period) {

            case "Last 3 Months":
                return 3;

            case "Last 6 Months":
                return 6;

            case "Last 12 Months":
                return 12;

            default:
                return 6;
        }
    }

    // Filter monthly data
    private Map<String, Double> getFilteredData() {

        Map<String, Double> filteredData =
            new LinkedHashMap<>();

        int selectedMonths = getSelectedMonths();

        int startIndex = Math.max(
            0, monthlyUsage.size() - selectedMonths
        );

        int index = 0;

        for (Map.Entry<String, Double> entry
                : monthlyUsage.entrySet()) {

            if (index >= startIndex) {

                filteredData.put(
                    entry.getKey(),
                    entry.getValue()
                );
            }

            index++;
        }

        return filteredData;
    }

    // Display selected chart
    private void displayChart() {

        Map<String, Double> filteredData =
            getFilteredData();

        JFreeChart chart;

        if (currentChartType.equals("Line")) {

            chart = ChartGenerator.createLineChart(
                filteredData
            );

        } else {

            chart = ChartGenerator.createBarChart(
                filteredData
            );
        }

        view.displayChart(chart);
    }

    // Update summary cards: this month so far, last month, and the projection vs last month.
    // Same rule as the Dashboard, so both screens always agree.
    private void updateStatistics() {

        YearMonth thisMonth = YearMonth.now();

        UsageAnalyzer.MonthSoFar soFar =
            UsageAnalyzer.usageSoFar(readings, thisMonth);

        double previousUsage =
            usageByMonth.getOrDefault(thisMonth.minusMonths(1), baseline);

        double projected = com.aquasense.util.BillCalculator.projectMonthEnd(
            soFar.usage, soFar.daysCounted, thisMonth.lengthOfMonth());

        view.updateStatistics(
            soFar.usage,
            previousUsage,
            projected
        );
    }
}
