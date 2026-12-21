
package com.aquasense.controller;

import javax.swing.JOptionPane;

import com.aquasense.view.AdminView;
import com.aquasense.view.LoginView;
import com.aquasense.view.UserManagementView;
import com.aquasense.view.TariffManagementView;

public class AdminController {

    private final AdminView view;

    public AdminController(AdminView view) {

        this.view = view;

        initializeListeners();
    }

    private void initializeListeners() {

        view.getBtnUserManagement().addActionListener(e -> {
            openUserManagement();
        });

        view.getBtnTariffManagement().addActionListener(e -> {
            openTariffManagement();
        });

        view.getBtnLogout().addActionListener(e -> {
            logout();
        });
    }

    // Open User Management
    private void openUserManagement() {

        UserManagementView userView =
            new UserManagementView();

        new UserManagementController(userView, view);

        view.setVisible(false);

        userView.setVisible(true);
    }

    // Open Tariff Management
    private void openTariffManagement() {

        TariffManagementView tariffView =
            new TariffManagementView();

        new TariffManagementController(tariffView, view);

        view.setVisible(false);

        tariffView.setVisible(true);
    }

    // Logout Confirmation
    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            view,
            "Are you sure you want to logout?",
            "Logout Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            view.dispose();

            // Back to the Login screen
            LoginView loginView = new LoginView();
            new UserController(loginView);
            loginView.setVisible(true);
        }
    }
}
