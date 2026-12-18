
package com.aquasense.controller;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import com.aquasense.view.AdminView;
import com.aquasense.view.TariffManagementView;

public class TariffManagementController {

    private final TariffManagementView view;
    private final AdminView adminView;

    private int nextTariffId = 7;

    public TariffManagementController(
        TariffManagementView view,
        AdminView adminView
    ) {

        this.view = view;
        this.adminView = adminView;

        loadSampleTariffs();
        initializeListeners();
        updateStatistics();
    }

    // Temporary sample data
    private void loadSampleTariffs() {

        DefaultTableModel model = view.getTableModel();

        model.setRowCount(0);

        model.addRow(new Object[]{
            1, "Melaka", 0.0, 20.0, 0.50
        });

        model.addRow(new Object[]{
            2, "Melaka", 20.0, 35.0, 1.00
        });

        model.addRow(new Object[]{
            3, "Melaka", 35.0, "Unlimited", 1.50
        });

        model.addRow(new Object[]{
            4, "Johor", 0.0, 20.0, 0.80
        });

        model.addRow(new Object[]{
            5, "Johor", 20.0, 35.0, 1.80
        });

        model.addRow(new Object[]{
            6, "Johor", 35.0, "Unlimited", 2.50
        });
    }

    // Initialize button events
    private void initializeListeners() {

        view.getBtnSearch().addActionListener(e -> {
            searchTariff();
        });

        view.getTxtSearch().addActionListener(e -> {
            searchTariff();
        });

        view.getBtnRefresh().addActionListener(e -> {
            refreshTariffs();
        });

        view.getBtnAdd().addActionListener(e -> {
            addTariff();
        });

        view.getBtnUpdate().addActionListener(e -> {
            updateTariff();
        });

        view.getBtnDelete().addActionListener(e -> {
            deleteTariff();
        });

        view.getBtnClear().addActionListener(e -> {
            clearFields();
        });

        view.getBtnBack().addActionListener(e -> {
            view.dispose();
        });

        // Fill form when a row is selected
        view.getTariffTable()
            .getSelectionModel()
            .addListSelectionListener(e -> {

                if (!e.getValueIsAdjusting()) {
                    displaySelectedTariff();
                }
            });

        // Return to Admin Dashboard
        view.addWindowListener(
            new java.awt.event.WindowAdapter() {

                @Override
                public void windowClosed(
                    java.awt.event.WindowEvent e
                ) {

                    adminView.setVisible(true);
                }
            }
        );
    }

    // Search tariff by ID or state
    private void searchTariff() {

        String keyword = view.getTxtSearch()
                             .getText()
                             .trim();

        if (keyword.isEmpty()) {

            view.getSorter().setRowFilter(null);

        } else {

            view.getSorter().setRowFilter(
                RowFilter.regexFilter(
                    "(?i)" + Pattern.quote(keyword),
                    0, 1
                )
            );
        }

        clearFields();
    }

    // Refresh tariff list
    private void refreshTariffs() {

        view.getTxtSearch().setText("");
        view.getSorter().setRowFilter(null);

        clearFields();
        updateStatistics();
    }

    // Get selected model row
    private int getSelectedRow() {

        int selectedRow =
            view.getTariffTable().getSelectedRow();

        if (selectedRow == -1) {
            return -1;
        }

        return view.getTariffTable()
                   .convertRowIndexToModel(selectedRow);
    }

    // Display selected tariff in form
    private void displaySelectedTariff() {

        int row = getSelectedRow();

        if (row == -1) {
            return;
        }

        DefaultTableModel model = view.getTableModel();

        view.getCmbState().setSelectedItem(
            model.getValueAt(row, 1).toString()
        );

        view.getTxtMinUsage().setText(
            model.getValueAt(row, 2).toString()
        );

        String maxUsage =
            model.getValueAt(row, 3).toString();

        if (maxUsage.equals("Unlimited")) {

            view.getTxtMaxUsage().setText("");

        } else {

            view.getTxtMaxUsage().setText(maxUsage);
        }

        view.getTxtRate().setText(
            model.getValueAt(row, 4).toString()
        );
    }

    // Validate user input
    private Object[] validateInput(int excludedRow) {

        String state =
            view.getCmbState().getSelectedItem().toString();

        String minText =
            view.getTxtMinUsage().getText().trim();

        String maxText =
            view.getTxtMaxUsage().getText().trim();

        String rateText =
            view.getTxtRate().getText().trim();

        if (state.equals("Select State")) {

            showWarning("Please select a state.");
            return null;
        }

        if (minText.isEmpty() || rateText.isEmpty()) {

            showWarning(
                "Minimum usage and rate are required."
            );

            return null;
        }

        try {

            double min = Double.parseDouble(minText);

            double max = maxText.isEmpty()
                ? Double.POSITIVE_INFINITY
                : Double.parseDouble(maxText);

            double rate = Double.parseDouble(rateText);

            if (!Double.isFinite(min) ||
                !Double.isFinite(rate) ||
                (!maxText.isEmpty() && !Double.isFinite(max))) {

                showWarning("Please enter valid finite numbers.");
                return null;
            }

            if (min < 0) {

                showWarning(
                    "Minimum usage cannot be negative."
                );

                return null;
            }

            if (max <= min) {

                showWarning(
                    "Maximum usage must be greater than minimum usage."
                );

                return null;
            }

            if (rate <= 0) {

                showWarning(
                    "Tariff rate must be greater than zero."
                );

                return null;
            }

            // Prevent overlapping tariff ranges
            if (hasOverlappingRange(
                state, min, max, excludedRow
            )) {

                showWarning(
                    "This usage range overlaps an existing tariff."
                );

                return null;
            }

            Object maxValue = Double.isInfinite(max)
                ? "Unlimited"
                : max;

            return new Object[]{
                state, min, maxValue, rate
            };

        } catch (NumberFormatException e) {

            showWarning("Please enter valid numeric values.");

            return null;
        }
    }

    // Check whether tariff ranges overlap
    private boolean hasOverlappingRange(
        String state,
        double min,
        double max,
        int excludedRow
    ) {

        DefaultTableModel model = view.getTableModel();

        for (int i = 0; i < model.getRowCount(); i++) {

            if (i == excludedRow) {
                continue;
            }

            String existingState =
                model.getValueAt(i, 1).toString();

            if (!existingState.equalsIgnoreCase(state)) {
                continue;
            }

            double existingMin = Double.parseDouble(
                model.getValueAt(i, 2).toString()
            );

            String existingMaxText =
                model.getValueAt(i, 3).toString();

            double existingMax =
                existingMaxText.equals("Unlimited")
                ? Double.POSITIVE_INFINITY
                : Double.parseDouble(existingMaxText);

            if (min < existingMax && max > existingMin) {

                return true;
            }
        }

        return false;
    }

    // Add new tariff
    private void addTariff() {

        Object[] data = validateInput(-1);

        if (data == null) {
            return;
        }

        view.getTableModel().addRow(new Object[]{
            nextTariffId++,
            data[0],
            data[1],
            data[2],
            data[3]
        });

        view.getTxtSearch().setText("");
        view.getSorter().setRowFilter(null);

        updateStatistics();
        clearFields();

        JOptionPane.showMessageDialog(
            view,
            "Tariff added successfully."
        );
    }

    // Update selected tariff
    private void updateTariff() {

        int row = getSelectedRow();

        if (row == -1) {

            showWarning(
                "Please select a tariff to update."
            );

            return;
        }

        Object[] data = validateInput(row);

        if (data == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            view,
            "Are you sure you want to update this tariff?",
            "Update Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        DefaultTableModel model = view.getTableModel();

        model.setValueAt(data[0], row, 1);
        model.setValueAt(data[1], row, 2);
        model.setValueAt(data[2], row, 3);
        model.setValueAt(data[3], row, 4);

        updateStatistics();
        clearFields();

        JOptionPane.showMessageDialog(
            view,
            "Tariff updated successfully."
        );
    }

    // Delete selected tariff
    private void deleteTariff() {

        int row = getSelectedRow();

        if (row == -1) {

            showWarning(
                "Please select a tariff to delete."
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            view,
            "Are you sure you want to delete this tariff?",
            "Delete Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            view.getTableModel().removeRow(row);

            updateStatistics();
            clearFields();

            JOptionPane.showMessageDialog(
                view,
                "Tariff deleted successfully."
            );
        }
    }

    // Clear form
    private void clearFields() {

        view.getTariffTable().clearSelection();

        view.getCmbState().setSelectedIndex(0);
        view.getTxtMinUsage().setText("");
        view.getTxtMaxUsage().setText("");
        view.getTxtRate().setText("");
    }

    // Update statistics
    private void updateStatistics() {

        DefaultTableModel model = view.getTableModel();

        int totalTariffs = model.getRowCount();

        Set<String> states = new HashSet<>();

        for (int i = 0; i < totalTariffs; i++) {

            states.add(
                model.getValueAt(i, 1).toString()
            );
        }

        view.updateStatistics(
            totalTariffs, states.size()
        );
    }

    // Display warning message
    private void showWarning(String message) {

        JOptionPane.showMessageDialog(
            view,
            message,
            "Invalid Input",
            JOptionPane.WARNING_MESSAGE
        );
    }
}
