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
    private static final Color PRIMARY = new Color(14, 116, 144);
    private static final Color BACKGROUND = new Color(240, 249, 255);
    private static final Color TEXT_GREY = new Color(100, 116, 139);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Alert Date", "For Month", "Reading Entered (date)", "Projected (m³)",
                          "Last Month (m³)", "Increase", "Message"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // table is read-only
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel countLabel = new JLabel(" ");
    private final JButton backButton = new JButton("Back");

    public AlertHistoryView() {
        setTitle("AquaSense - Alert History");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 520);
        setLocationRelativeTo(null);
        setContentPane(buildContent());
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        // header (same colour as the Dashboard)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("Alert History");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        // table of alerts
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(236, 254, 255));
        int[] widths = {95, 110, 160, 95, 105, 70, 420};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        countLabel.setForeground(TEXT_GREY);
        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        center.add(countLabel, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        // bottom bar with Back button
        backButton.setPreferredSize(new Dimension(120, 36));
        backButton.setFocusPainted(false);
        backButton.setBackground(new Color(236, 254, 255));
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
            String.format("%.1f", projectedM3),
            String.format("%.1f", lastMonthM3),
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
