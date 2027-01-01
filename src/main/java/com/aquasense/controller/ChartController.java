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

    private com.aquasense.model.User user;
    private List<MeterReading> readingsCache=java.util.Collections.emptyList();
    private Map<String, Double> monthlyUsage = new LinkedHashMap<>();

    private String currentChartType = "Line";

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
            List<MeterReading> readings =
                readingDAO.getAllReadings(userId);

            readingsCache=readings;
            user=new com.aquasense.dao.UserDAO().findById(userId);
            view.setMonths(com.aquasense.util.HistoryPeriods.months(readings,user==null?null:user.getBaselineMonth(),YearMonth.now()));
        } catch (SQLException e) {
            readingsCache=java.util.Collections.emptyList(); user=null;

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

        view.addEndListener(e -> { updateStatistics(); displayChart(); });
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

            case "1 Month": return 1;
            case "24 Months": return 24;
            case "3 Months":
                return 3;

            case "6 Months":
                return 6;

            case "12 Months":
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

        for(int i=selectedMonths-1;i>=0;i--){
            YearMonth m=view.selectedEnd().minusMonths(i);
            UsageAnalyzer.MonthSoFar period=UsageAnalyzer.usageSoFar(readingsCache,m);
            filteredData.put(m.format(MONTH_LABEL)+(period.available()&&(!period.complete(m)||period.apportioned)?"*":""),period.available()?period.usage:null);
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

        chart.setTitle("Recorded / allocated monthly usage (* partial or estimated)");
        if(getSelectedMonths()>6) chart.getCategoryPlot().getDomainAxis().setCategoryLabelPositions(org.jfree.chart.axis.CategoryLabelPositions.UP_45);
        view.displayChart(chart);
    }

    // Update summary cards: latest month vs the month before it
    private void updateStatistics() {

        view.setPeriodTitles(view.selectedEnd());
        if(user==null){view.updateStatistics(Double.NaN,Double.NaN);return;}
        com.aquasense.util.UsageSummary x=new com.aquasense.util.UsageSummary(readingsCache,user,view.selectedEnd(),null);
        view.updateStatistics(x.fullUsage,x.previous);
    }
}
