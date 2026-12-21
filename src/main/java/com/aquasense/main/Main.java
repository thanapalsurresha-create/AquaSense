package com.aquasense.main;

import com.aquasense.controller.UserController;
import com.aquasense.view.LoginView;
import javax.swing.SwingUtilities;

/** Starting point of AquaSense: opens the Login screen first. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginView loginView = new LoginView();
            new UserController(loginView);
            loginView.setVisible(true);
        });
    }
}
