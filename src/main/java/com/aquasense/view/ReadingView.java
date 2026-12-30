package com.aquasense.view;

import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;


public class ReadingView extends JFrame {
	
	private static final long serialVersionUID = 1L;

    private static final Color PRIMARY =
            new Color(14, 116, 144);

    private static final Color BACKGROUND =
            new Color(240, 249, 255);

    private static final Color TEXT_DARK =
            new Color(15, 23, 42);

    private static final Color BORDER =
            new Color(226, 232, 240);

    private final JButton calendarButton = new JButton("Calendar");
    private final JTextField dateField =
            new JTextField(LocalDate.now().toString());

    private final JTextField readingField =
            new JTextField();

    private final JTextField noteField =
            new JTextField();

    private final JTextField searchField =
            new JTextField(20);

    private final JButton addButton =
            new JButton("Add Reading");

    private final JButton updateButton =
            new JButton("Update");

    private final JButton deleteButton =
            new JButton("Delete");

    private final JButton searchButton =
            new JButton("Search");

    private final JButton refreshButton =
            new JButton("Refresh");

    private final JButton clearButton =
            new JButton("Clear");

    private final JButton backButton =
            new JButton("Back");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "Reading ID",
                            "Date",
                            "Meter Reading (m³)",
                            "Water Usage (m³)",
                            "Note"
                    }, 0) {

                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }
            };

    private final JTable readingTable =
            new JTable(tableModel);

    public ReadingView() {

        setTitle("AquaSense - Meter Readings");
        setSize(1000, 680);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setContentPane(buildContent());
    }

    // Main layout
    private JPanel buildContent() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildMain(), BorderLayout.CENTER);

        return root;
    }

    // Header section
    private JPanel buildHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(PRIMARY);
        header.setBorder(
                BorderFactory.createEmptyBorder(
                        14, 20, 14, 20));

        JLabel title = new JLabel("AquaSense");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 22));

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Meter Readings");

        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 14));

        subtitle.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);

        return header;
    }

    // Main content section
    private JPanel buildMain() {

        JPanel main = new JPanel(new BorderLayout(0, 15));

        main.setBackground(BACKGROUND);

        main.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        JLabel title = new JLabel("Manage Meter Readings");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        title.setForeground(TEXT_DARK);

        top.add(title, BorderLayout.NORTH);
        top.add(buildForm(), BorderLayout.CENTER);

        main.add(top, BorderLayout.NORTH);
        main.add(buildTable(), BorderLayout.CENTER);
        main.add(buildBottomButtons(), BorderLayout.SOUTH);

        return main;
    }

    // Reading input form
    private JPanel buildForm() {

        JPanel panel = new JPanel(new BorderLayout(10, 12));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                15, 15, 15, 15)));

        JPanel fields = new JPanel(new GridLayout(3, 2, 10, 10));

        fields.setOpaque(false);

        fields.add(new JLabel("Reading Date (e.g. 2026-12-30 or 20261230):"));
        // date box + calendar button
        JPanel dateRow = new JPanel(new BorderLayout(6, 0));
        dateRow.setOpaque(false);
        dateRow.add(dateField, BorderLayout.CENTER);
        calendarButton.setToolTipText("Pick the date from a calendar");
        calendarButton.setFocusPainted(false);
        calendarButton.addActionListener(e -> {
            LocalDate start;
            try {
                start = com.aquasense.util.DateInput.parse(dateField.getText());
            } catch (Exception ex) {
                start = LocalDate.now();
            }
            LocalDate chosen = new DatePickerDialog(this, start).pick();
            if (chosen != null) {
                dateField.setText(chosen.toString());
            }
        });
        dateRow.add(calendarButton, BorderLayout.EAST);
        fields.add(dateRow);

        fields.add(new JLabel("Meter Reading (m³):"));
        fields.add(readingField);

        fields.add(new JLabel("Note (Optional):"));
        fields.add(noteField);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        buttons.setOpaque(false);

        styleButton(addButton, PRIMARY, Color.WHITE);
        styleButton(clearButton, BORDER, TEXT_DARK);

        buttons.add(addButton);
        buttons.add(clearButton);

        panel.add(fields, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    // Reading history and search
    private JPanel buildTable() {

        JPanel panel = new JPanel(new BorderLayout(0, 12));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                15, 15, 15, 15)));

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        searchPanel.setOpaque(false);

        searchPanel.add(new JLabel("Search by Date:"));
        searchPanel.add(searchField);

        styleButton(searchButton, PRIMARY, Color.WHITE);
        styleButton(refreshButton, BORDER, TEXT_DARK);

        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);
        JLabel searchExample = new JLabel("e.g. 2026-12-03, 20261203 or 2026-12");
        searchExample.setForeground(new Color(100, 116, 139));
        searchExample.setFont(new Font("SansSerif", Font.ITALIC, 12));
        searchPanel.add(searchExample);

        readingTable.setRowHeight(28);
        readingTable.setFillsViewportHeight(true);

        readingTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        readingTable.getTableHeader()
                .setBackground(PRIMARY);

        readingTable.getTableHeader()
                .setForeground(Color.WHITE);

        readingTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12));

        readingTable.getTableHeader()
                .setReorderingAllowed(false);

        JScrollPane scrollPane =
                new JScrollPane(readingTable);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // Update, delete and back buttons
    private JPanel buildBottomButtons() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setOpaque(false);

        JPanel rightButtons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        rightButtons.setOpaque(false);

        styleButton(backButton, BORDER, TEXT_DARK);

        styleButton(updateButton, PRIMARY, Color.WHITE);

        styleButton(deleteButton,
                new Color(220, 38, 38), Color.WHITE);

        rightButtons.add(updateButton);
        rightButtons.add(deleteButton);

        panel.add(backButton, BorderLayout.WEST);
        panel.add(rightButtons, BorderLayout.EAST);

        return panel;
    }

    // Button styling
    private void styleButton(
            JButton button, Color background, Color foreground) {

        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        button.setPreferredSize(new Dimension(130, 35));
    }

    // Methods for ReadingController

    public String getReadingDate() {
        return dateField.getText().trim();
    }

    public String getReadingValue() {
        return readingField.getText().trim();
    }

    public String getNote() {
        return noteField.getText().trim();
    }

    public String getSearchText() {
        return searchField.getText().trim();
    }

    public JTable getReadingTable() {
        return readingTable;
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public int getSelectedReadingId() {

        int row = readingTable.getSelectedRow();

        if (row == -1) {
            return -1;
        }

        int modelRow =
                readingTable.convertRowIndexToModel(row);

        return Integer.parseInt(
                tableModel.getValueAt(modelRow, 0).toString());
    }

    public void setFormValues(
            String date, String reading, String note) {

        dateField.setText(date);
        readingField.setText(reading);
        noteField.setText(note);
    }

    public void clearForm() {

        dateField.setText(LocalDate.now().toString());
        readingField.setText("");
        noteField.setText("");
        readingTable.clearSelection();
    }

    public void clearSearch() {
        searchField.setText("");
    }

    public void showMessage(String message) {

        JOptionPane.showMessageDialog(this, message);
    }

    public void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmDelete() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this reading?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        return choice == JOptionPane.YES_OPTION;
    }

    public void addAddListener(ActionListener listener) {
        addButton.addActionListener(listener);
    }

    public void addUpdateListener(ActionListener listener) {
        updateButton.addActionListener(listener);
    }

    public void addDeleteListener(ActionListener listener) {
        deleteButton.addActionListener(listener);
    }

    public void addSearchListener(ActionListener listener) {
        searchButton.addActionListener(listener);
    }

    public void addRefreshListener(ActionListener listener) {
        refreshButton.addActionListener(listener);
    }

    public void addClearListener(ActionListener listener) {
        clearButton.addActionListener(listener);
    }

    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }

}
