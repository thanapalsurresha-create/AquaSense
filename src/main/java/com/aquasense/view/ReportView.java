
package com.aquasense.view;

import javax.swing.*;
import java.awt.*;

import com.aquasense.controller.ReportController;

public class ReportView extends JFrame {

    private static final long serialVersionUID = 1L;

    private JComboBox<String> cmbMonth;
    private JComboBox<Integer> cmbYear;

    private JTextArea txtSummary;

    private JButton btnViewSummary;
    private JButton btnExportPDF;
    private JButton btnBack;

    public ReportView() {

        setTitle("AquaSense - Monthly Water Usage Report");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(
            new BorderLayout(15, 15)
        );

        mainPanel.setBackground(
            Theme.BG
        );

        // Header
        JPanel headerPanel = new JPanel(
            new BorderLayout()
        );

        headerPanel.setBackground(Theme.HEADER);

        headerPanel.setBorder(Theme.glowLine(
            BorderFactory.createEmptyBorder(
                20, 25, 20, 25
            )
        ));

        JLabel title = new JLabel("AquaSense");

        title.setFont(
            new Font("Arial", Font.BOLD, 28)
        );

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Monthly Water Usage Report"
        );

        subtitle.setFont(
            new Font("Arial", Font.PLAIN, 16)
        );

        subtitle.setForeground(Color.WHITE);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Content Panel
        JPanel contentPanel = new JPanel(
            new BorderLayout(15, 15)
        );

        contentPanel.setOpaque(false);

        contentPanel.setBorder(
            BorderFactory.createEmptyBorder(
                10, 25, 20, 25
            )
        );

        // Filter Panel
        JPanel filterPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 15, 10)
        );

        filterPanel.setOpaque(false);

        String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
        };

        cmbMonth = new JComboBox<>(months);

        cmbMonth.setSelectedIndex(11);

        // Last year and this year
        int thisYear = java.time.Year.now().getValue();
        Integer[] years = {thisYear - 1, thisYear};

        cmbYear = new JComboBox<>(years);

        cmbYear.setSelectedItem(thisYear);

        btnViewSummary = createButton(
            "View Summary",
            Theme.PRIMARY
        );

        filterPanel.add(new JLabel("Select Month:"));
        filterPanel.add(cmbMonth);

        filterPanel.add(new JLabel("Select Year:"));
        filterPanel.add(cmbYear);

        filterPanel.add(btnViewSummary);

        contentPanel.add(
            filterPanel, BorderLayout.NORTH
        );

        // Report Summary
        JPanel summaryPanel = new JPanel(
            new BorderLayout()
        );

        summaryPanel.setBackground(Theme.SURFACE);

        summaryPanel.setBorder(
            BorderFactory.createTitledBorder(
                "Report Summary"
            )
        );

        txtSummary = new JTextArea();

        txtSummary.setEditable(false);
        txtSummary.setBackground(Theme.BG);
        txtSummary.setForeground(Theme.ACCENT);   // terminal-style report

        txtSummary.setFont(
            new Font("Monospaced", Font.PLAIN, 16)
        );

        txtSummary.setMargin(
            new Insets(20, 20, 20, 20)
        );

        txtSummary.setLineWrap(true);
        txtSummary.setWrapStyleWord(true);

        summaryPanel.add(
            new JScrollPane(txtSummary),
            BorderLayout.CENTER
        );

        contentPanel.add(
            summaryPanel, BorderLayout.CENTER
        );

        // Bottom Buttons
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 10)
        );

        buttonPanel.setOpaque(false);

        btnExportPDF = createButton(
            "Export PDF",
            new Color(30, 130, 80)
        );

        btnBack = createButton(
            "Back",
            Theme.TEXT_MUTED
        );

        buttonPanel.add(btnExportPDF);
        buttonPanel.add(btnBack);

        contentPanel.add(
            buttonPanel, BorderLayout.SOUTH
        );

        mainPanel.add(
            contentPanel, BorderLayout.CENTER
        );

        setContentPane(mainPanel);
    }

    // Create styled button
    private JButton createButton(
            String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);

        button.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        button.setPreferredSize(
            new Dimension(140, 38)
        );

        button.setFocusPainted(false);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // Display report summary
    public void displaySummary(String summary) {

        txtSummary.setText(summary);
        txtSummary.setCaretPosition(0);
    }

    // Getter methods
    public JComboBox<String> getCmbMonth() {
        return cmbMonth;
    }

    public JComboBox<Integer> getCmbYear() {
        return cmbYear;
    }

    public JButton getBtnViewSummary() {
        return btnViewSummary;
    }

    public JButton getBtnExportPDF() {
        return btnExportPDF;
    }

    public JButton getBtnBack() {
        return btnBack;
    }

    // Temporary main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ReportView view = new ReportView();

            new ReportController(view);

            view.setVisible(true);
        });
    }
}
