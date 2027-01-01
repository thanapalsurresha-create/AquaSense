
package com.aquasense.view;

import javax.swing.*;
import java.awt.*;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import com.aquasense.controller.ChartController;

public class UsageChartView extends JFrame {

    private static final long serialVersionUID = 1L;

    private JLabel lblCurrentUsage;
    private JLabel lblPreviousUsage;
    private JLabel lblUsageDifference;

    private JComboBox<String> cmbPeriod;
    private JComboBox<java.time.YearMonth> cmbEnd = new JComboBox<>();
    private JLabel currentTitle, previousTitle, compareTitle;
    private boolean fillingPeriods;
    private final java.time.format.DateTimeFormatter monthFormat=java.time.format.DateTimeFormatter.ofPattern("MMM yyyy",java.util.Locale.ENGLISH);
    public void setMonths(java.util.List<java.time.YearMonth> months) {
        java.time.YearMonth selected=(java.time.YearMonth)cmbEnd.getSelectedItem();
        fillingPeriods=true;
        cmbEnd.removeAllItems();
        for(java.time.YearMonth m:months) cmbEnd.addItem(m);
        if(months.contains(selected)) cmbEnd.setSelectedItem(selected);
        fillingPeriods=false;
    }
    public java.time.YearMonth selectedEnd() {
        java.time.YearMonth end=(java.time.YearMonth)cmbEnd.getSelectedItem();
        return end==null?java.time.YearMonth.now():end;
    }
    public void addEndListener(java.awt.event.ActionListener l) {
        cmbEnd.addActionListener(e->{if(!fillingPeriods) l.actionPerformed(e);});
    }
    public void setPeriodTitles(java.time.YearMonth m) {
        currentTitle.setText((m.equals(java.time.YearMonth.now())?"Projected ":"Full-month ")+m.format(monthFormat));
        previousTitle.setText("Previous: "+m.minusMonths(1).format(monthFormat));
        compareTitle.setText("Monthly change (%)");
    }

    private JButton btnLineChart;
    private JButton btnBarChart;
    private JButton btnRefresh;
    private JButton btnBack;

    private JPanel chartContainer;

    public UsageChartView() {

        setTitle("AquaSense - Water Usage Analytics");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Main Panel
        JPanel mainPanel = new JPanel(
            new BorderLayout(15, 15)
        );

        mainPanel.setBackground(
            Theme.BG
        );

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.setBackground(Theme.HEADER);

        headerPanel.setBorder(Theme.glowLine(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel title = new JLabel("AquaSense");

        title.setFont(
            new Font("Arial", Font.BOLD, 28)
        );

        title.setForeground(Color.WHITE);

        JLabel subtitle =
            new JLabel("Water Usage Analytics");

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
            BorderFactory.createEmptyBorder(10, 25, 20, 25)
        );

        // Statistics Panel
        JPanel statsPanel = new JPanel(
            new GridLayout(1, 3, 15, 10)
        );

        statsPanel.setOpaque(false);

        lblCurrentUsage = new JLabel("0 m3");
        lblPreviousUsage = new JLabel("0 m3");
        lblUsageDifference = new JLabel("0%");

        statsPanel.add(createStatsCard(
            "Projected This Month (" + java.time.YearMonth.now().format(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy", java.util.Locale.ENGLISH)) + ")",
            lblCurrentUsage
        ));

        statsPanel.add(createStatsCard(
            "Previous Month (" + java.time.YearMonth.now().minusMonths(1).format(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy", java.util.Locale.ENGLISH)) + ")",
            lblPreviousUsage
        ));

        statsPanel.add(createStatsCard(
            "Projected vs Previous Month",
            lblUsageDifference
        ));

        // Filter Panel
        JPanel filterPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        filterPanel.setOpaque(false);

        String[] periods = {
            "1 Month", "3 Months", "6 Months", "12 Months", "24 Months"
        };

        cmbPeriod = new JComboBox<>(periods);
        cmbPeriod.setSelectedIndex(2);

        btnLineChart = createButton(
            "Line Chart", Theme.PRIMARY
        );

        btnBarChart = createButton(
            "Bar Chart", Theme.PRIMARY
        );

        btnRefresh = createButton(
            "Refresh", Theme.TEXT_MUTED
        );

        cmbEnd.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus) {
                super.getListCellRendererComponent(list,value,index,selected,focus);
                if(value instanceof java.time.YearMonth) setText(((java.time.YearMonth)value).format(monthFormat));
                return this;
            }
        });
        filterPanel.add(new JLabel("End month:"));
        filterPanel.add(cmbEnd);
        filterPanel.add(new JLabel("Period:"));
        filterPanel.add(cmbPeriod);
        filterPanel.add(btnLineChart);
        filterPanel.add(btnBarChart);
        filterPanel.add(btnRefresh);

        JPanel topPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        topPanel.setOpaque(false);

        topPanel.add(statsPanel, BorderLayout.NORTH);
        topPanel.add(filterPanel, BorderLayout.SOUTH);

        contentPanel.add(topPanel, BorderLayout.NORTH);

        // Chart Container
        chartContainer = new JPanel(new BorderLayout());

        chartContainer.setBackground(Theme.SURFACE);

        chartContainer.setBorder(
            BorderFactory.createLineBorder(
                Theme.BORDER
            )
        );

        contentPanel.add(
            chartContainer,
            BorderLayout.CENTER
        );

        // Bottom Panel
        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        bottomPanel.setOpaque(false);

        btnBack = createButton(
            "Back", Theme.TEXT_MUTED
        );

        bottomPanel.add(new JLabel("* Partial or allocated recorded usage; missing months have no value."));
        bottomPanel.add(btnBack);

        contentPanel.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    // Create statistics card
    private JPanel createStatsCard(
            String title, JLabel value) {

        JPanel panel = new JPanel(
            new BorderLayout(5, 5)
        );

        panel.setBackground(Theme.SURFACE);

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    Theme.BORDER
                ),
                BorderFactory.createEmptyBorder(
                    15, 15, 15, 15
                )
            )
        );

        JLabel titleLabel = new JLabel(title);
        if(value==lblCurrentUsage) currentTitle=titleLabel;
        else if(value==lblPreviousUsage) previousTitle=titleLabel;
        else compareTitle=titleLabel;

        titleLabel.setFont(
            new Font("Arial", Font.PLAIN, 15)
        );

        value.setFont(
            new Font("Arial", Font.BOLD, 28)
        );

        value.setForeground(
            Theme.PRIMARY
        );

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);

        return panel;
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
            new Dimension(120, 35)
        );

        button.setFocusPainted(false);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // Display generated chart
    public void displayChart(JFreeChart chart) {

        chartContainer.removeAll();

        ChartPanel chartPanel = new ChartPanel(chart);

        chartPanel.setMouseWheelEnabled(true);

        chartContainer.add(
            chartPanel, BorderLayout.CENTER
        );

        chartContainer.revalidate();
        chartContainer.repaint();
    }

    // Update usage statistics
    public void updateStatistics(
            double currentUsage,
            double previousUsage) {

        lblCurrentUsage.setText(
            com.aquasense.util.UsageSummary.fmt(currentUsage,"m³")
        );

        lblPreviousUsage.setText(
            com.aquasense.util.UsageSummary.fmt(previousUsage,"m³")
        );

        if (!Double.isFinite(currentUsage) || !Double.isFinite(previousUsage) || previousUsage<=0) {

            lblUsageDifference.setText("N/A");
            lblUsageDifference.setForeground(Color.GRAY);

            return;
        }

        double difference =
            ((currentUsage - previousUsage)
                / previousUsage) * 100;

        lblUsageDifference.setText(
            String.format("%+.2f%%", difference)
        );

        if (difference > 0) {

            lblUsageDifference.setForeground(
                new Color(190, 60, 60)
            );

        } else if (difference < 0) {

            lblUsageDifference.setForeground(
                new Color(30, 130, 80)
            );

        } else {

            lblUsageDifference.setForeground(
                Theme.PRIMARY
            );
        }
    }

    // Getter methods
    public JComboBox<String> getCmbPeriod() {
        return cmbPeriod;
    }

    public JButton getBtnLineChart() {
        return btnLineChart;
    }

    public JButton getBtnBarChart() {
        return btnBarChart;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }

    public JButton getBtnBack() {
        return btnBack;
    }

    // Temporary main method for independent testing
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            UsageChartView view =
                new UsageChartView();

            new ChartController(view);

            view.setVisible(true);
        });
    }
}
