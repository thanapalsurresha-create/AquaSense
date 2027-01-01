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

    public ReportController(ReportView view, int userId) {

        this.view = view;
        this.userId = userId;

        try {
            User u=new UserDAO().findById(userId);
            List<YearMonth> months=com.aquasense.util.HistoryPeriods.months(new ReadingDAO().getAllReadings(userId),u==null?null:u.getBaselineMonth(),YearMonth.now());
            view.getCmbYear().removeAllItems();
            java.util.Set<Integer> years=new java.util.LinkedHashSet<>();
            for(YearMonth m:months) years.add(m.getYear());
            for(Integer year:years) view.getCmbYear().addItem(year);
        } catch(SQLException ex) { view.displaySummary("Unable to list historical years: "+ex.getMessage()); }
        view.getCmbYear().setSelectedItem(YearMonth.now().getYear());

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

    private com.aquasense.util.UsageSummary summary;
    private void displaySummary() {
        try {
            User u=new UserDAO().findById(userId);
            if(u==null)throw new SQLException("User not found.");
            username=u.getFullName();state=u.getState();
            YearMonth m=getSelectedYearMonth();
            summary=null;
            if(m.isAfter(YearMonth.now())) { view.displaySummary("Future month unavailable."); return; }
            summary=new com.aquasense.util.UsageSummary(new ReadingDAO().getAllReadings(userId),u,m,new TariffDAO().getSchedule(state,m));
            view.displaySummary(reportText(summary));
        }catch(SQLException ex){summary=null;view.displaySummary("Cannot load report: "+ex.getMessage());}
    }
    private String reportText(com.aquasense.util.UsageSummary x){
        return "MONTHLY WATER USAGE SUMMARY REPORT\n===================================\n\n"
            +"Username: "+username+"\nState: "+state+"\nReport period: "+x.month+"\n"
            +"Coverage: "+x.period.description(x.month)+"\n"
            +"Recorded/allocated usage: "+com.aquasense.util.UsageSummary.fmt(x.period.usage,"m³")+"\n"
            +"Previous month ("+x.month.minusMonths(1)+"): "+com.aquasense.util.UsageSummary.fmt(x.previous,"m³")+" ("+x.previousSource+")\n"
            +(x.current?"Projected":"Full-month")+" usage: "+com.aquasense.util.UsageSummary.fmt(x.fullUsage,"m³")+"\n"
            +"Comparable change: "+com.aquasense.util.UsageSummary.fmt(x.change,"%")+"\n"
            +"Tiered charge on covered usage: "+com.aquasense.util.UsageSummary.money(x.tiered)+"\n"
            +"Estimated monthly bill: "+com.aquasense.util.UsageSummary.money(x.fullBill)+"\n"
            +x.projectionExplanation()+"\n"+x.comparisonExplanation()+"\n"+x.billNote()+"\n\nEstimate only; not an official water bill.";
    }

    // Export report to PDF
    private void exportPDF() {

        displaySummary();
        if(summary==null){ JOptionPane.showMessageDialog(view,"No report available for this period."); return;}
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
            username.replaceAll("[^A-Za-z0-9_-]","_") + "_" +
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

            PDFReportGenerator.generateReport(file,username,state,summary);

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
