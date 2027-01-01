
package com.aquasense.controller;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.regex.Pattern;

import com.aquasense.dao.UserDAO;
import com.aquasense.model.User;
import com.aquasense.view.UserManagementView;
import com.aquasense.view.AdminView;

public class UserManagementController {

    private final UserManagementView view;
    private final AdminView adminView;
    private final UserDAO userDAO = new UserDAO();

    public UserManagementController(
        UserManagementView view,
        AdminView adminView
    ) {

        this.view = view;
        this.adminView = adminView;

        loadUsers();
        initializeListeners();
        updateStatistics();
    }

    // Load all users from MySQL (active and deactivated)
    private void loadUsers() {

        DefaultTableModel model = view.getTableModel();

        model.setRowCount(0);

        try {
            for (User user : userDAO.getUsersByStatus(true)) {
                addUserRow(model, user, "Active");
            }

            for (User user : userDAO.getUsersByStatus(false)) {
                addUserRow(model, user, "Inactive");
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                view,
                "Could not load users.\n" +
                "Please make sure MySQL (XAMPP) is running.\n\n" +
                e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void addUserRow(
        DefaultTableModel model, User user, String status
    ) {
        model.addRow(new Object[]{
            user.getUserId(),
            user.getFullName(),
            user.getEmail(),
            user.getState(),
            status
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

        } else if (!keyword.matches("^[\\w @.+-]+$")) {

            javax.swing.JOptionPane.showMessageDialog(view,
                "Wrong search format: \"" + keyword + "\"\nUse only letters, numbers, spaces and @ . - _\nExample: 2, Demo Household or user@aquasense.com",
                "Invalid Search", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;

        } else {

            view.getSorter().setRowFilter(
                RowFilter.regexFilter(
                    "(?i)" + Pattern.quote(keyword),
                    0, 1, 2
                )
            );

            if (view.getSorter().getViewRowCount() == 0) {
                javax.swing.JOptionPane.showMessageDialog(view,
                    "No result found for \"" + keyword + "\".",
                    "Search", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    // Refresh user list
    private void refreshUsers() {

        view.getTxtSearch().setText("");
        view.getSorter().setRowFilter(null);
        view.getUserTable().clearSelection();

        loadUsers();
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

            int userId = Integer.parseInt(
                model.getValueAt(modelRow, 0).toString()
            );

            try {
                // Admin accounts cannot be deactivated (someone must manage the system)
                User user = userDAO.findById(userId);

                if (user != null && user.isAdmin()
                        && newStatus.equals("Inactive")) {

                    JOptionPane.showMessageDialog(
                        view,
                        "Admin accounts cannot be deactivated.",
                        "Not Allowed",
                        JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                if(!userDAO.setActive(userId,newStatus.equals("Active"))) { JOptionPane.showMessageDialog(view,"No user status changed."); refreshUsers(); return; }

                model.setValueAt(newStatus, modelRow, 4);

                updateStatistics();

                JOptionPane.showMessageDialog(
                    view,
                    "User status updated successfully."
                );

            } catch (SQLException e) {

                JOptionPane.showMessageDialog(
                    view,
                    "Could not update user status.\n\n" +
                    e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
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
