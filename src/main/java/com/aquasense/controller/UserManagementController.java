
package com.aquasense.controller;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.regex.Pattern;

import com.aquasense.view.UserManagementView;
import com.aquasense.view.AdminView;

public class UserManagementController {

    private final UserManagementView view;
    private final AdminView adminView;

    public UserManagementController(
        UserManagementView view,
        AdminView adminView
    ) {

        this.view = view;
        this.adminView = adminView;

        loadSampleUsers();
        initializeListeners();
        updateStatistics();
    }

    // Temporary sample data
    private void loadSampleUsers() {

        DefaultTableModel model = view.getTableModel();

        model.setRowCount(0);

        model.addRow(new Object[]{
            1, "Ali", "ali@gmail.com",
            "Melaka", "Active"
        });

        model.addRow(new Object[]{
            2, "Tan", "tan@gmail.com",
            "Johor", "Active"
        });

        model.addRow(new Object[]{
            3, "Siti", "siti@gmail.com",
            "Selangor", "Inactive"
        });

        model.addRow(new Object[]{
            4, "Kumar", "kumar@gmail.com",
            "Melaka", "Active"
        });

        model.addRow(new Object[]{
            5, "Lim", "lim@gmail.com",
            "Penang", "Active"
        });
    }

    // Initialize button events
    private void initializeListeners() {

        view.getBtnSearch().addActionListener(e -> {
            searchUser();
        });

        view.getTxtSearch().addActionListener(e -> {
            searchUser();
        });

        view.getBtnRefresh().addActionListener(e -> {
            refreshUsers();
        });

        view.getBtnActivate().addActionListener(e -> {
            changeUserStatus("Active");
        });

        view.getBtnDeactivate().addActionListener(e -> {
            changeUserStatus("Inactive");
        });

        view.getBtnBack().addActionListener(e -> {
            view.dispose();
        });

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

    // Search user
    private void searchUser() {

        String keyword = view.getTxtSearch()
                             .getText()
                             .trim();

        if (keyword.isEmpty()) {

            view.getSorter().setRowFilter(null);

        } else {

            view.getSorter().setRowFilter(
                RowFilter.regexFilter(
                    "(?i)" + Pattern.quote(keyword),
                    0, 1, 2
                )
            );
        }
    }

    // Refresh user list
    private void refreshUsers() {

        view.getTxtSearch().setText("");
        view.getSorter().setRowFilter(null);
        view.getUserTable().clearSelection();

        updateStatistics();
    }

    // Activate or deactivate user
    private void changeUserStatus(String newStatus) {

        int selectedRow =
            view.getUserTable().getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                view,
                "Please select a user first.",
                "No User Selected",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int modelRow =
            view.getUserTable()
                .convertRowIndexToModel(selectedRow);

        DefaultTableModel model = view.getTableModel();

        String username =
            model.getValueAt(modelRow, 1).toString();

        String currentStatus =
            model.getValueAt(modelRow, 4).toString();

        if (currentStatus.equals(newStatus)) {

            JOptionPane.showMessageDialog(
                view,
                "This user is already " +
                newStatus.toLowerCase() + "."
            );

            return;
        }

        String action = newStatus.equals("Active")
                        ? "activate"
                        : "deactivate";

        int choice = JOptionPane.showConfirmDialog(
            view,
            "Are you sure you want to " + action +
            " user " + username + "?",
            "Confirm User Status",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            model.setValueAt(newStatus, modelRow, 4);

            updateStatistics();

            JOptionPane.showMessageDialog(
                view,
                "User status updated successfully."
            );
        }
    }

    // Update user statistics
    private void updateStatistics() {

        DefaultTableModel model = view.getTableModel();

        int total = model.getRowCount();
        int active = 0;
        int inactive = 0;

        for (int i = 0; i < total; i++) {

            String status =
                model.getValueAt(i, 4).toString();

            if (status.equals("Active")) {
                active++;
            } else if (status.equals("Inactive")) {
                inactive++;
            }
        }

        view.updateStatistics(
            total, active, inactive
        );
    }
}
