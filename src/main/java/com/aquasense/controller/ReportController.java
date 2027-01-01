package com.aquasense.controller;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.aquasense.dao.ReadingDAO;
import com.aquasense.dao.TariffDAO;
import com.aquasense.dao.UserDAO;
import com.aquasense.model.MeterReading;
import com.aquasense.model.TariffRate;
import com.aquasense.model.User;
import com.aquasense.util.BillCalculator;
import com.aquasense.util.UsageAnalyzer;
import com.aquasense.view.ReportView;
import com.aquasense.util.PDFReportGenerator;

public class ReportController {

    private static final int DEMO_USER_ID = 2;   // "Demo Household" in aquasense.sql

    private final ReportView view;

    private final int userId;

    // User information (from the database)
    private String username = "-";
    private String state = "Melaka";

    // Monthly usage worked out from the user's meter readings
    private Map<YearMonth, Double> monthlyUsage;

    // Tariff blocks for the user's state
    private List<TariffRate> rates = new ArrayList<>();

    // Raw readings and last month's usage from registration (same as the Dashboard)
    private List<MeterReading> readings = new ArrayList<>();
    private double baseline = 0;
    private String tariffState = "Melaka";   // state whose rates are really used

    public ReportController(ReportView view, int userId) {

        this.view = view;
        this.userId = userId;

        loadData();

        // Start on the current month
        view.getCmbMonth().setSelectedIndex(
            YearMonth.now().getMonthValue() - 1
        );

        initializeListeners();

        displaySummary();
    }

    // Used for testing without login: shows the demo household
    public ReportController(ReportView view) {
        this(view, DEMO_USER_ID);
    }

    // Load user, readings and tariff rates from MySQL
    private void loadData() {

        monthlyUsage = new java.util.LinkedHashMap<>();

        try {
            User user = new UserDAO().findById(userId);

            if (user != null) {
                username = user.getFullName();
                if (user.getState() != null) {
                    state = user.getState();
                }
                baseline = user.getBaselineUsage();
            }

            readings = new ReadingDAO().getAllReadings(userId);

            monthlyUsage = UsageAnalyzer.monthlyUsage(readings);

            rates = new TariffDAO().getRatesByState(state);
            tariffState = state;
            if (rates.isEmpty()) {
                // no tariff for this state yet: use Melaka, like the Dashboard
                rates = new TariffDAO().getRatesByState("Melaka");
                tariffState = "Melaka";
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                view,
                "Could not load report data.\n" +
                "Please make sure MySQL (XAMPP) is running.\n\n" +
                e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Initialize button events
    private void initializeListeners() {

        view.getBtnViewSummary().addActionListener(e -> {

            displaySummary();
        });

        view.getCmbMonth().addActionListener(e -> {

            displaySummary();
        });

        view.getCmbYear().addActionListener(e -> {

            displaySummary();
        });

        view.getBtnExportPDF().addActionListener(e -> {

            exportPDF();
        });

        view.getBtnBack().addActionListener(e -> {

            view.dispose();
        });
    }

    // Get selected month index
    private int getSelectedMonthIndex() {

        return view.getCmbMonth().getSelectedIndex();
    }

    // Get selected month
    private String getSelectedMonth() {

        return view.getCmbMonth()
                   .getSelectedItem()
                   .toString();
    }

    // Get selected year
    private int getSelectedYear() {

        return (Integer)
            view.getCmbYear().getSelectedItem();
    }

    // Selected month as YearMonth
    private YearMonth getSelectedYearMonth() {

        return YearMonth.of(
            getSelectedYear(),
            getSelectedMonthIndex() + 1
        );
    }

    // Get current month usage (0 if there are no readings for that month)
    private double getCurrentUsage() {

        if (isCurrentMonth()) {
            return UsageAnalyzer.usageSoFar(readings, getSelectedYearMonth()).usage;
        }
        return monthlyUsage.getOrDefault(
            getSelectedYearMonth(), 0.0
        );
    }

    // Get previous month usage
    private double getPreviousUsage() {

        return monthlyUsage.getOrDefault(
            getSelectedYearMonth().minusMonths(1),
            isCurrentMonth() ? baseline : 0.0
        );
    }

    // True when the selected month is the month we are in now (not finished yet)
    private boolean isCurrentMonth() {
        return getSelectedYearMonth().equals(YearMonth.now());
    }

    // Projected month-end usage for the current month (same rule as the Dashboard)
    private double getProjectedUsage() {
        YearMonth month = getSelectedYearMonth();
        UsageAnalyzer.MonthSoFar soFar = UsageAnalyzer.usageSoFar(readings, month);
        return BillCalculator.projectMonthEnd(
            soFar.usage, soFar.daysCounted, month.lengthOfMonth());
    }

    // Usage used for the comparison: projection for this month, real usage for past months
    private double getComparedUsage() {
        return isCurrentMonth() ? getProjectedUsage() : getCurrentUsage();
    }

    // Get previous month name
    private String getPreviousMonth() {

        YearMonth selectedMonth = YearMonth.of(
            getSelectedYear(),
            getSelectedMonthIndex() + 1
        );

        return selectedMonth.minusMonths(1).format(
            DateTimeFormatter.ofPattern(
                "MMMM yyyy", Locale.ENGLISH
            )
        );
    }

    // Get estimated bill (tiered rates for the user's state)
    private double getEstimatedBill() {

        // this month: bill for the projected month-end usage; past months: the real bill
        double usage = getComparedUsage();
        double bill = BillCalculator.calculateBill(usage, rates);
        if (usage > 0) {
            // a monthly bill is never lower than the minimum charge
            bill = BillCalculator.applyMinimumCharge(bill, BillCalculator.minimumChargeFor(tariffState));
        }
        return bill;
    }

    // Display report summary
    private void displaySummary() {

        double currentUsage = getCurrentUsage();

        double previousUsage = getPreviousUsage();

        double estimatedBill = getEstimatedBill();

        String difference = "N/A";

        if (previousUsage > 0) {

            double percentage =
                ((getComparedUsage() - previousUsage)
                    / previousUsage) * 100;

            difference = String.format(
                Locale.US, "%+.2f%%", percentage
            );
        }

        StringBuilder summary = new StringBuilder();

        summary.append(
            "MONTHLY WATER USAGE SUMMARY REPORT\n"
        );

        summary.append(
            "===================================\n\n"
        );

        summary.append("Username          : ")
               .append(username).append("\n");

        summary.append("State             : ")
               .append(state).append("\n");

        summary.append("Report Period     : ")
               .append(getSelectedMonth())
               .append(" ")
               .append(getSelectedYear())
               .append("\n");

        summary.append("Previous Period   : ")
               .append(getPreviousMonth())
               .append("\n\n");

        summary.append("WATER USAGE INFORMATION\n");

        summary.append(
            "-----------------------------------\n"
        );

        summary.append(String.format(
            Locale.US,
            "Previous Usage    : %.2f m3\n",
            previousUsage
        ));

        summary.append(String.format(
            Locale.US,
            "Current Usage     : %.2f m3%s\n",
            currentUsage,
            getSelectedYearMonth().equals(YearMonth.now())
                ? "  (so far, month not finished)"
                : ""
        ));

        if (isCurrentMonth()) {
            summary.append(String.format(
                Locale.US,
                "Projected Usage   : %.2f m3  (by end of month)\n",
                getProjectedUsage()
            ));
        }

        summary.append(isCurrentMonth() ? "Projected vs Last: " : "Usage Difference  : ")
               .append(difference)
               .append("\n");

        summary.append(String.format(
            Locale.US,
            "Estimated Bill    : RM %.2f%s\n\n",
            estimatedBill,
            isCurrentMonth() ? "  (projected month-end bill)" : ""
        ));

        summary.append(
            "Data Source: AquaSense database (meter readings)\n\n"
        );

        summary.append(
            "Click Export PDF to save the report."
        );

        view.displaySummary(summary.toString());
    }

    // Export report to PDF
    private void exportPDF() {

        JFileChooser fileChooser = new JFileChooser();

        fileChooser.setDialogTitle(
            "Save Monthly Water Usage Report"
        );

        fileChooser.setAcceptAllFileFilterUsed(false);

        fileChooser.setFileFilter(
            new FileNameExtensionFilter(
                "PDF Files (*.pdf)", "pdf"
            )
        );

        String fileName =
            "AquaSense_Report_" +
            username + "_" +
            getSelectedMonth() + "_" +
            getSelectedYear() + ".pdf";

        fileChooser.setSelectedFile(
            new File(fileName)
        );

        int result = fileChooser.showSaveDialog(view);

        if (result != JFileChooser.APPROVE_OPTION) {

            return;
        }

        File file = fileChooser.getSelectedFile();

        // Ensure PDF extension
        if (!file.getName()
                 .toLowerCase(Locale.ROOT)
                 .endsWith(".pdf")) {

            file = new File(
                file.getAbsolutePath() + ".pdf"
            );
        }

        // Prevent accidental file overwrite
        if (file.exists()) {

            int choice = JOptionPane.showConfirmDialog(
                view,
                "The file already exists. Replace it?",
                "Overwrite Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (choice != JOptionPane.YES_OPTION) {

                return;
            }
        }

        try {

            PDFReportGenerator.generateReport(
                file,
                username,
                state,
                getSelectedMonth(),
                getSelectedYear(),
                getPreviousMonth(),
                getCurrentUsage(),
                getPreviousUsage(),
                getEstimatedBill(),
                isCurrentMonth() ? getProjectedUsage() : -1
            );

            JOptionPane.showMessageDialog(
                view,
                "PDF Report generated successfully!\n\n" +
                "Saved at:\n" +
                file.getAbsolutePath(),
                "Export Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                view,
                "Failed to generate PDF report.\n" +
                e.getMessage(),
                "Export Error",
                JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }
}
