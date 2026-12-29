
package com.aquasense.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

public class UserManagementView extends JFrame {

    private static final long serialVersionUID = 1L;

    private JTable userTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField txtSearch;

    private JButton btnSearch;
    private JButton btnRefresh;
    private JButton btnActivate;
    private JButton btnDeactivate;
    private JButton btnBack;

    private JLabel lblTotalUsers;
    private JLabel lblActiveUsers;
    private JLabel lblInactiveUsers;

    public UserManagementView() {

        setTitle("AquaSense - User Management");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(240, 248, 255));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(14, 116, 144));
        headerPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel title = new JLabel("AquaSense");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("User Management");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(Color.WHITE);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Content Panel
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 25, 10, 25)
        );

        // Statistics Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 10));
        statsPanel.setOpaque(false);

        lblTotalUsers = new JLabel("0");
        lblActiveUsers = new JLabel("0");
        lblInactiveUsers = new JLabel("0");

        statsPanel.add(createStatsCard(
            "Total Users", lblTotalUsers,
            new Color(14, 116, 144)
        ));

        statsPanel.add(createStatsCard(
            "Active Users", lblActiveUsers,
            new Color(30, 130, 80)
        ));

        statsPanel.add(createStatsCard(
            "Inactive Users", lblInactiveUsers,
            new Color(190, 60, 60)
        ));

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);

        txtSearch = new JTextField(25);

        btnSearch = createButton(
            "Search", new Color(14, 116, 144)
        );

        btnRefresh = createButton(
            "Refresh", new Color(100, 110, 120)
        );

        searchPanel.add(new JLabel("Search User:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);
        JLabel searchExample = new JLabel("e.g.  2,  Demo Household  or  user@aquasense.com");
        searchExample.setForeground(new Color(100, 116, 139));
        searchExample.setFont(new Font("SansSerif", Font.ITALIC, 12));
        searchPanel.add(searchExample);
        txtSearch.setToolTipText("e.g.  2,  Demo Household  or  user@aquasense.com");

        JPanel topPanel = new JPanel(new BorderLayout(10, 15));
        topPanel.setOpaque(false);
        topPanel.add(statsPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        contentPanel.add(topPanel, BorderLayout.NORTH);

        // User Table
        String[] columns = {
            "User ID",
            "Username",
            "Email",
            "State",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        userTable = new JTable(tableModel);
        userTable.setRowHeight(30);
        userTable.setFont(new Font("Arial", Font.PLAIN, 14));
        userTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        userTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        sorter = new TableRowSorter<>(tableModel);
        userTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(userTable);

        contentPanel.add(scrollPane, BorderLayout.CENTER);

        // Action Buttons
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 10)
        );

        buttonPanel.setOpaque(false);

        btnActivate = createButton(
            "Activate", new Color(30, 130, 80)
        );

        btnDeactivate = createButton(
            "Deactivate", new Color(190, 60, 60)
        );

        btnBack = createButton(
            "Back", new Color(100, 110, 120)
        );

        buttonPanel.add(btnActivate);
        buttonPanel.add(btnDeactivate);
        buttonPanel.add(btnBack);

        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    // Create statistics card
    private JPanel createStatsCard(
        String title, JLabel value, Color color
    ) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(180, 210, 230)
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(
            new Font("Arial", Font.PLAIN, 15)
        );

        value.setFont(
            new Font("Arial", Font.BOLD, 28)
        );

        value.setForeground(color);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);

        return panel;
    }

    // Create styled button
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);

        button.setPreferredSize(new Dimension(120, 35));

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // Update statistics
    public void updateStatistics(
        int total, int active, int inactive
    ) {

        lblTotalUsers.setText(String.valueOf(total));
        lblActiveUsers.setText(String.valueOf(active));
        lblInactiveUsers.setText(String.valueOf(inactive));
    }

    // Getter methods
    public JTable getUserTable() {
        return userTable;
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public TableRowSorter<DefaultTableModel> getSorter() {
        return sorter;
    }

    public JTextField getTxtSearch() {
        return txtSearch;
    }

    public JButton getBtnSearch() {
        return btnSearch;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }

    public JButton getBtnActivate() {
        return btnActivate;
    }

    public JButton getBtnDeactivate() {
        return btnDeactivate;
    }

    public JButton getBtnBack() {
        return btnBack;
    }
}
