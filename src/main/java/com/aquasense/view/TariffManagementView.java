
package com.aquasense.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

public class TariffManagementView extends JFrame {

    private static final long serialVersionUID = 1L;

    private JTable tariffTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField txtSearch;
    private JTextField txtMinUsage;
    private JTextField txtMaxUsage;
    private JTextField txtRate;

    private JComboBox<String> cmbState;

    private JButton btnSearch;
    private JButton btnRefresh;
    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JButton btnBack;
    private JButton btnPublish, btnPublished;
    public JButton getBtnPublished(){return btnPublished;}
    public JButton getBtnPublish(){return btnPublish;}

    private JLabel lblTotalTariffs;
    private JLabel lblTotalStates;

    public TariffManagementView() {

        setTitle("AquaSense - Tariff Management");
        setSize(1150, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Theme.BG);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Theme.HEADER);

        headerPanel.setBorder(Theme.glowLine(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel title = new JLabel("AquaSense");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Water Tariff Management");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(Color.WHITE);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Content Panel
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setOpaque(false);

        contentPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 25, 15, 25)
        );

        // Statistics
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 15, 10));
        statsPanel.setOpaque(false);

        lblTotalTariffs = new JLabel("0");
        lblTotalStates = new JLabel("0");

        statsPanel.add(
            createStatsCard("Total Tariff Rates", lblTotalTariffs)
        );

        statsPanel.add(
            createStatsCard("Total States", lblTotalStates)
        );

        // Search Panel
        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        searchPanel.setOpaque(false);

        txtSearch = new JTextField(25);

        btnSearch = createButton(
            "Search", Theme.PRIMARY
        );

        btnRefresh = createButton(
            "Refresh", Theme.TEXT_MUTED
        );

        searchPanel.add(new JLabel("Search Tariff:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);
        JLabel searchExample = new JLabel("e.g.  1  or  Melaka");
        searchExample.setForeground(Theme.TEXT_MUTED);
        searchExample.setFont(new Font("SansSerif", Font.ITALIC, 12));
        searchPanel.add(searchExample);
        txtSearch.setToolTipText("e.g.  1  or  Melaka");

        JPanel topPanel = new JPanel(new BorderLayout(10, 15));
        topPanel.setOpaque(false);

        topPanel.add(statsPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        contentPanel.add(topPanel, BorderLayout.NORTH);

        // Tariff Table
        String[] columns = {
            "Tariff ID",
            "State",
            "Min Usage (m3)",
            "Max Usage (m3)",
            "Rate (RM/m3)"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tariffTable = new JTable(tableModel);

        tariffTable.setRowHeight(30);
        tariffTable.setFont(new Font("Arial", Font.PLAIN, 14));

        tariffTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        tariffTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        sorter = new TableRowSorter<>(tableModel);
        tariffTable.setRowSorter(sorter);

        contentPanel.add(
            new JScrollPane(tariffTable),
            BorderLayout.CENTER
        );

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 10));

        formPanel.setBackground(Theme.SURFACE);

        formPanel.setBorder(
            BorderFactory.createTitledBorder("Tariff Information")
        );

        String[] states = {
            "Select State",
            "Johor",
            "Kedah",
            "Kelantan",
            "Melaka",
            "Negeri Sembilan",
            "Pahang",
            "Pulau Pinang",
            "Perak",
            "Perlis",
            "Sabah",
            "Sarawak",
            "Selangor",
            "Terengganu",
            "Kuala Lumpur",
            "Putrajaya",
            "Labuan"
        };

        cmbState = new JComboBox<>(states);

        txtMinUsage = new JTextField();
        txtMaxUsage = new JTextField();
        txtRate = new JTextField();

        txtMaxUsage.setToolTipText(
            "Leave blank for unlimited maximum usage"
        );

        formPanel.add(new JLabel("State:"));
        formPanel.add(new JLabel("Minimum Usage (m3):"));
        formPanel.add(new JLabel("Maximum Usage (m3):"));
        formPanel.add(new JLabel("Rate (RM/m3):"));

        formPanel.add(cmbState);
        formPanel.add(txtMinUsage);
        formPanel.add(txtMaxUsage);
        formPanel.add(txtRate);

        // Action Buttons
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 10)
        );

        buttonPanel.setOpaque(false);

        btnAdd = createButton(
            "Add", new Color(30, 130, 80)
        );

        btnUpdate = createButton(
            "Update", Theme.PRIMARY
        );

        btnDelete = createButton(
            "Delete", new Color(190, 60, 60)
        );

        btnClear = createButton(
            "Clear", Theme.TEXT_MUTED
        );

        btnBack = createButton(
            "Back", Theme.TEXT_MUTED
        );

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        btnPublish = createButton("Publish tariff", new Color(8,145,178));
        buttonPanel.add(btnPublish);
        btnPublished = createButton("View published", Theme.PRIMARY);
        buttonPanel.add(btnPublished);
        buttonPanel.add(btnBack);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setOpaque(false);

        bottomPanel.add(formPanel, BorderLayout.NORTH);

        bottomPanel.add(
            new JLabel("Draft blocks only. Select a state and Publish tariff to activate a complete schedule."),
            BorderLayout.CENTER
        );

        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        contentPanel.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    // Create Statistics Card
    private JPanel createStatsCard(String title, JLabel value) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Theme.SURFACE);

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    Theme.BORDER
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 15));

        value.setFont(new Font("Arial", Font.BOLD, 28));
        value.setForeground(Theme.PRIMARY);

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
        button.setPreferredSize(new Dimension(120, 35));
        button.setFocusPainted(false);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // Update Statistics
    public void updateStatistics(int totalTariffs, int totalStates) {

        lblTotalTariffs.setText(String.valueOf(totalTariffs));
        lblTotalStates.setText(String.valueOf(totalStates));
    }

    // Getter Methods
    public JTable getTariffTable() {
        return tariffTable;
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

    public JComboBox<String> getCmbState() {
        return cmbState;
    }

    public JTextField getTxtMinUsage() {
        return txtMinUsage;
    }

    public JTextField getTxtMaxUsage() {
        return txtMaxUsage;
    }

    public JTextField getTxtRate() {
        return txtRate;
    }

    public JButton getBtnSearch() {
        return btnSearch;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }

    public JButton getBtnAdd() {
        return btnAdd;
    }

    public JButton getBtnUpdate() {
        return btnUpdate;
    }

    public JButton getBtnDelete() {
        return btnDelete;
    }

    public JButton getBtnClear() {
        return btnClear;
    }

    public JButton getBtnBack() {
        return btnBack;
    }
}
