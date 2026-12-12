
package com.aquasense.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.jfree.chart.JFreeChart;

import com.aquasense.view.UsageChartView;
import com.aquasense.util.ChartGenerator;

public class ChartController {

    private final UsageChartView view;

    private Map<String, Double> monthlyUsage;

    private String currentChartType = "Line";

    public ChartController(UsageChartView view) {

        this.view = view;

        loadSampleData();
        initializeListeners();
        updateStatistics();
        displayChart();
    }

    // Temporary monthly water usage data
    private void loadSampleData() {

        monthlyUsage = new LinkedHashMap<>();

        monthlyUsage.put("Jan", 17.0);
        monthlyUsage.put("Feb", 19.0);
        monthlyUsage.put("Mar", 20.0);
        monthlyUsage.put("Apr", 16.0);
        monthlyUsage.put("May", 22.0);
        monthlyUsage.put("Jun", 20.0);
        monthlyUsage.put("Jul", 18.0);
        monthlyUsage.put("Aug", 22.0);
        monthlyUsage.put("Sep", 19.0);
        monthlyUsage.put("Oct", 25.0);
        monthlyUsage.put("Nov", 21.0);
        monthlyUsage.put("Dec", 30.0);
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

            loadSampleData();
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

    // Update summary cards
    private void updateStatistics() {

        double currentUsage =
            monthlyUsage.getOrDefault("Dec", 0.0);

        double previousUsage =
            monthlyUsage.getOrDefault("Nov", 0.0);

        view.updateStatistics(
            currentUsage,
            previousUsage
        );
    }
}
