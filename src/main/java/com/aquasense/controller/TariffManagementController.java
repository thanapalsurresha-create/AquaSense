
package com.aquasense.controller;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import java.sql.SQLException;
import com.aquasense.dao.TariffDAO;
import com.aquasense.model.TariffRate;
import com.aquasense.view.AdminView;
import com.aquasense.view.TariffManagementView;

public class TariffManagementController {

    private final TariffManagementView view;
    private final AdminView adminView;

    private final TariffDAO tariffDAO = new TariffDAO();

    public TariffManagementController(
        TariffManagementView view,
        AdminView adminView
    ) {

        this.view = view;
        this.adminView = adminView;

        loadTariffs();
        initializeListeners();
        updateStatistics();
    }

    // Load all active tariff blocks from MySQL
    private void loadTariffs() {

        DefaultTableModel model = view.getTableModel();

        model.setRowCount(0);

        try {
            for (TariffRate rate : tariffDAO.getAllRates()) {

                Object maxValue = rate.getMaxUsage() == null
                    ? "Unlimited"
                    : rate.getMaxUsage();

                model.addRow(new Object[]{
                    rate.getTariffId(),
                    rate.getState(),
                    rate.getMinUsage(),
                    maxValue,
                    rate.getRatePerM3()
                });
            }

        } catch (SQLException e) {
            showDatabaseError("load tariffs", e);
        }
    }

    // Turn validated form data into a TariffRate object
    private TariffRate toTariffRate(int tariffId, Object[] data) {

        Double max = data[2] instanceof Double
            ? (Double) data[2]
            : null;   // "Unlimited"

        return new TariffRate(
            tariffId,
            data[0].toString(),
            (Double) data[1],
            max,
            (Double) data[3]
        );
    }

    private void showDatabaseError(String action, SQLException e) {

        JOptionPane.showMessageDialog(
            view,
            "Could not " + action + ".\n" +
            "Please make sure MySQL (XAMPP) is running.\n\n" +
            e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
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

        view.getBtnPublished().addActionListener(e -> showPublished());
        view.getBtnPublish().addActionListener(e -> {
            String state=(String)view.getCmbState().getSelectedItem();
            if(state==null || state.equals("Select State")) {showWarning("Select the state whose draft you want to publish.");return;}
            String month=javax.swing.JOptionPane.showInputDialog(view,"Effective month (YYYY-MM):",java.time.YearMonth.now().plusMonths(1).toString());
            if(month==null) return;
            String min=javax.swing.JOptionPane.showInputDialog(view,"Minimum monthly charge (RM):");
            if(min==null) return;
            try {
                new com.aquasense.dao.TariffDAO().publish(state.trim(),java.time.YearMonth.parse(month.trim()),Double.parseDouble(min.trim()));
                javax.swing.JOptionPane.showMessageDialog(view,"Tariff published. Existing historical schedules are unchanged.");
            } catch(Exception ex) { javax.swing.JOptionPane.showMessageDialog(view,"Cannot publish: "+ex.getMessage()); }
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

    /** Read-only preview of the exact schedule used for a household in this month. */
    private void showPublished() {
        String state=(String)view.getCmbState().getSelectedItem();
        if(state==null || state.equals("Select State")) {showWarning("Select a state first.");return;}
        String selected=JOptionPane.showInputDialog(view,"Which tariff month? (YYYY-MM)",java.time.YearMonth.now().toString());
        if(selected==null)return;
        try {
            java.time.YearMonth month=java.time.YearMonth.parse(selected.trim());
            com.aquasense.model.TariffSchedule x=tariffDAO.getSchedule(state,month);
            if(x==null) {showWarning("No published tariff for "+state+" in "+month+".");return;}
            StringBuilder text=new StringBuilder(state+" — "+month+"\nEffective: "+x.effectiveMonth+"\nMinimum: RM "+String.format("%.2f",x.minimum)+"\n\n");
            for(TariffRate rate:x.rates) text.append(String.format("%.2f to %s m³: RM %.2f per m³%n",rate.getMinUsage(),rate.getMaxUsage()==null?"unlimited":rate.getMaxUsage().toString(),rate.getRatePerM3()));
            JOptionPane.showMessageDialog(view,text.toString(),"Published tariff (read only)",JOptionPane.INFORMATION_MESSAGE);
        } catch(java.time.format.DateTimeParseException ex) { showWarning("Enter a valid month, e.g. 2027-01."); }
        catch(SQLException ex) { showDatabaseError("load published tariff",ex); }
    }

    // Search tariff by ID or state
    private void searchTariff() {

        String keyword = view.getTxtSearch()
                             .getText()
                             .trim();

        if (keyword.isEmpty()) {

            view.getSorter().setRowFilter(null);

        } else if (!keyword.matches("^[A-Za-z0-9 ]+$")) {

            javax.swing.JOptionPane.showMessageDialog(view,
                "Wrong search format: \"" + keyword + "\"\nSearch by tariff ID (number) or state name only.\nExample: 1 or Melaka",
                "Invalid Search", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;

        } else {

            view.getSorter().setRowFilter(
                RowFilter.regexFilter(
                    "(?i)" + Pattern.quote(keyword),
                    0, 1
                )
            );

            if (view.getSorter().getViewRowCount() == 0) {
                javax.swing.JOptionPane.showMessageDialog(view,
                    "No result found for \"" + keyword + "\".",
                    "Search", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }
        }

        clearFields();
    }

    // Refresh tariff list
    private void refreshTariffs() {

        view.getTxtSearch().setText("");
        view.getSorter().setRowFilter(null);

        loadTariffs();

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

            if (min>99999999.99 || (Double.isFinite(max)&&max>99999999.99) || rate>9999.99 || java.math.BigDecimal.valueOf(min).stripTrailingZeros().scale()>2 || (Double.isFinite(max)&&java.math.BigDecimal.valueOf(max).stripTrailingZeros().scale()>2) || java.math.BigDecimal.valueOf(rate).stripTrailingZeros().scale()>2) {showWarning("Use at most two decimal places and stay within database limits.");return null;}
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

        try {
            tariffDAO.addRate(toTariffRate(0, data));
        } catch (SQLException e) {
            showDatabaseError("add the tariff", e);
            return;
        }

        loadTariffs();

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

        int tariffId = Integer.parseInt(
            view.getTableModel().getValueAt(row, 0).toString()
        );

        try {
            tariffDAO.updateRate(toTariffRate(tariffId, data));
        } catch (SQLException e) {
            showDatabaseError("update the tariff", e);
            return;
        }

        loadTariffs();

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

            int tariffId = Integer.parseInt(
                view.getTableModel().getValueAt(row, 0).toString()
            );

            try {
                // soft delete: the row stays in MySQL with is_deleted = 1
                tariffDAO.softDelete(tariffId);
            } catch (SQLException e) {
                showDatabaseError("delete the tariff", e);
                return;
            }

            loadTariffs();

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
