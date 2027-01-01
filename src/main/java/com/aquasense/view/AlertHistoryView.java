package com.aquasense.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Alert History screen: shows the high-usage alerts saved for the logged-in household.
 * VIEW only: it shows data and exposes the Back button. Logic is in AlertHistoryController.
 */
public class AlertHistoryView extends JFrame {
    private static final Color PRIMARY = Theme.PRIMARY;
    private static final Color BACKGROUND = Theme.BG;
    private static final Color TEXT_GREY = Theme.TEXT_MUTED;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Alert Date", "For Month", "Coverage ends", "Projected (m³)",
                          "Last Month (m³)", "Increase", "Message"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // table is read-only
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel countLabel = new JLabel(" ");
    private final JLabel detailLabel = new JLabel();
    private final JButton backButton = new JButton("Back");

    public AlertHistoryView() {
        setTitle("AquaSense - Alert History");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setContentPane(buildContent());
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        // header (same colour as the Dashboard)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER);
        header.setBorder(Theme.glowLine(BorderFactory.createEmptyBorder(14, 20, 14, 20)));
        JLabel title = new JLabel("Alert History");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        // table of alerts
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        int[] widths = {95, 115, 165, 115, 120, 75, 330};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.SURFACE);

        // explanation box: what an alert is and what to do
        JLabel info = new JLabel("<html><body style='width:760px'>"
            + "<b>What is an alert?</b> AquaSense warns you when this month's water use is going "
            + "much higher than last month.<br>"
            + "<b>Why does it happen?</b> From your meter readings, AquaSense projects your usage "
            + "to the end of the month. If the projection is more than <b>30% above last month</b> "
            + "(last month &times; 1.3), an alert is saved for each distinct high-usage calculation.<br>"
            + "<b>What data was used?</b> See the column <i>Coverage ends</i>. "
            + "Click a row to see the full explanation below.<br>"
            + "<b>What should I do?</b> Check for dripping taps, a running toilet or a leaking pipe, "
            + "and use less water for the rest of the month.</body></html>");
        info.setFont(new Font("SansSerif", Font.PLAIN, 13));
        info.setForeground(Theme.TEXT);
        JPanel infoBox = new JPanel(new BorderLayout());
        infoBox.setBackground(Theme.SURFACE_2);
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, PRIMARY),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        infoBox.add(info, BorderLayout.CENTER);

        countLabel.setForeground(TEXT_GREY);
        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(infoBox, BorderLayout.NORTH);
        north.add(countLabel, BorderLayout.SOUTH);

        // detail of the selected alert
        detailLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        detailLabel.setVerticalAlignment(JLabel.TOP);
        detailLabel.setText("<html><i>Click an alert in the table to see why it happened.</i></html>");
        JPanel detailBox = new JPanel(new BorderLayout());
        detailBox.setBackground(Theme.SURFACE);
        detailBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        detailBox.setPreferredSize(new Dimension(100, 120));
        detailBox.add(detailLabel, BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetail(table.getSelectedRow());
            }
        });

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        center.add(north, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        center.add(detailBox, BorderLayout.SOUTH);

        // bottom bar with Back button
        backButton.setPreferredSize(new Dimension(120, 36));
        backButton.setFocusPainted(false);
        backButton.setBackground(Theme.SURFACE_2);
        backButton.setForeground(PRIMARY);
        backButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        bottom.add(backButton);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        return root;
    }

    /** Explains one alert in plain words, using the values in its table row. */
    private void showDetail(int row) {
        if (row < 0) {
            return;
        }
        Object date = tableModel.getValueAt(row, 0), month = tableModel.getValueAt(row, 1),
               reading = tableModel.getValueAt(row, 2), projected = tableModel.getValueAt(row, 3),
               last = tableModel.getValueAt(row, 4), increase = tableModel.getValueAt(row, 5);
        double lastM3 = parse(last);
        String status=String.valueOf(tableModel.getValueAt(row,6));
        status=status.startsWith("[")&&status.contains("]")?status.substring(0,status.indexOf("]")+1):"[LEGACY]";
        detailLabel.setText(String.format("<html><body style='width:760px'>"
            + "<b>Alert on %s for %s — %s</b><br>"
            + "1. Usage coverage ends on <b>%s</b>.<br>"
            + "2. From your readings, AquaSense projected <b>%s m&sup3;</b> by the end of %s.<br>"
            + "3. Last month you used <b>%s m&sup3;</b>, so the alert limit is %s &times; 1.3 = <b>%.1f m&sup3;</b>.<br>"
            + "4. %s m&sup3; is above the limit (%s more than last month), so this alert was saved.</body></html>",
            date, month, status, reading, projected, month, last, last, lastM3 * 1.3, projected, increase));
    }

    private static double parse(Object value) {
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ------------------------------------------------- methods for the controller

    /** Removes all rows from the table. */
    public void clearAlerts() {
        tableModel.setRowCount(0);
    }

    /** Adds one alert as a row in the table. */
    public void addAlertRow(String date, String month, String readingEntered, double projectedM3,
                            double lastMonthM3, double percentIncrease, String message) {
        tableModel.addRow(new Object[] {
            date,
            month,
            readingEntered,
            String.format(java.util.Locale.US,"%.2f", projectedM3),
            String.format(java.util.Locale.US,"%.2f", lastMonthM3),
            String.format("+%.0f%%", percentIncrease),
            message
        });
    }

    public void setCountText(String text) {
        countLabel.setText(text);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void addBackListener(ActionListener l) {
        backButton.addActionListener(l);
    }
}
