
package com.aquasense.controller;

import java.io.File;
import java.util.Locale;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.aquasense.view.ReportView;
import com.aquasense.util.PDFReportGenerator;

public class ReportController {

    private final ReportView view;

    // Temporary user information
    private final String username = "Ali";
    private final String state = "Melaka";

    // Sample monthly usage data
    private final double[] monthlyUsage = {
        17.0, 19.0, 20.0, 16.0,
        22.0, 20.0, 18.0, 22.0,
        19.0, 25.0, 21.0, 30.0
    };

    // Sample estimated bills
    private final double[] monthlyBills = {
        8.50, 9.50, 10.00, 8.00,
        12.00, 10.00, 9.00, 12.00,
        9.50, 15.00, 11.00, 20.00
    };

    public ReportController(ReportView view) {

        this.view = view;

        initializeListeners();

        displaySummary();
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

    // Get current month usage
    private double getCurrentUsage() {

        return monthlyUsage[getSelectedMonthIndex()];
    }

    // Get previous month usage
    private double getPreviousUsage() {

        int index = getSelectedMonthIndex();

        if (index == 0) {

            // December 2025 sample baseline
            return 16.0;
        }

        return monthlyUsage[index - 1];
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

    // Get estimated bill
    private double getEstimatedBill() {

        return monthlyBills[getSelectedMonthIndex()];
    }

    // Display report summary
    private void displaySummary() {

        double currentUsage = getCurrentUsage();

        double previousUsage = getPreviousUsage();

        double estimatedBill = getEstimatedBill();

        String difference = "N/A";

        if (previousUsage > 0) {

            double percentage =
                ((currentUsage - previousUsage)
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
            "Current Usage     : %.2f m3\n",
            currentUsage
        ));

        summary.append("Usage Difference  : ")
               .append(difference)
               .append("\n");

        summary.append(String.format(
            Locale.US,
            "Estimated Bill    : RM %.2f\n\n",
            estimatedBill
        ));

        summary.append(
            "Data Source: Sample Data\n\n"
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
                getEstimatedBill()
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
