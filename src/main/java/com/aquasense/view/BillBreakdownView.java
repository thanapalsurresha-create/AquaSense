package com.aquasense.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * "How is my bill calculated?" window.
 * VIEW only: shows the tier table and the steps. The numbers come from DashboardController.
 */
public class BillBreakdownView extends JDialog {
    private static final Color PRIMARY = new Color(14, 116, 144);
    private static final Color BACKGROUND = new Color(240, 249, 255);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Block", "Water used (m³)", "Rate (RM per m³)", "Amount (RM)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JLabel titleLabel = new JLabel();
    private final JLabel totalLabel = new JLabel();
    private final JLabel stepsLabel = new JLabel();
    private final JButton closeButton = new JButton("Close");

    public BillBreakdownView(JFrame owner) {
        super(owner, "How is my bill calculated?", true);
        setSize(680, 600);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY);
        root.add(titleLabel, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new java.awt.Dimension(580, 110));

        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        totalLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.add(scroll, BorderLayout.CENTER);
        tablePanel.add(totalLabel, BorderLayout.SOUTH);

        stepsLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        stepsLabel.setVerticalAlignment(JLabel.TOP);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(tablePanel, BorderLayout.NORTH);
        center.add(stepsLabel, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        closeButton.setBackground(PRIMARY);
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(e -> dispose());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(closeButton, BorderLayout.EAST);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
    }

    public void setTitleText(String text) {
        titleLabel.setText(text);
    }

    /** Each row: {block, m3, rate, amount}. */
    public void setRows(List<Object[]> rows) {
        tableModel.setRowCount(0);
        for (Object[] r : rows) {
            tableModel.addRow(new Object[] {r[0], String.format("%.2f", (Double) r[1]),
                    String.format("%.2f", (Double) r[2]), String.format("%.2f", (Double) r[3])});
        }
    }

    public void setTotalText(String text) {
        totalLabel.setText(text);
    }

    /** HTML text explaining the steps. */
    public void setStepsHtml(String html) {
        stepsLabel.setText(html);
    }
}
