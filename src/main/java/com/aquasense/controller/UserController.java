package com.aquasense.controller;

import com.aquasense.dao.DBConnection;
import com.aquasense.model.User;
import com.aquasense.view.AdminView;
import com.aquasense.view.DashboardView;
import com.aquasense.view.LoginView;
import com.aquasense.view.RegisterView;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Controls LoginView and RegisterView, validates user input,
 * and opens DashboardView after a successful login.
 */
public class UserController {
    private static final String DEFAULT_ROLE = "HOUSEHOLD";

    private LoginView loginView;
    private RegisterView registerView;

    public UserController(LoginView loginView) {
        this.loginView = loginView;
        attachLoginListeners();
    }

    private void attachLoginListeners() {
        loginView.addLoginListener(e -> handleLogin());
        loginView.addGoRegisterListener(e -> openRegisterView());
    }

    private void openRegisterView() {
        loginView.setVisible(false);
        registerView = new RegisterView();
        registerView.addRegisterListener(e -> handleRegister());
        registerView.addBackLoginListener(e -> {
            registerView.dispose();
            loginView.setVisible(true);
        });
        registerView.setVisible(true);
    }

    private void handleLogin() {
        String email = loginView.getEmail();
        String password = loginView.getPassword();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(loginView,
                    "Please enter both email and password.",
                    "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = authenticateUser(email, password);
        if (user == null) {
            JOptionPane.showMessageDialog(loginView,
                    "Invalid email or password (or account deactivated).",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Open AdminView for ADMIN users, DashboardView for households
        loginView.dispose();
        if (user.isAdmin()) {
            // Admin -> Admin screen
            AdminView adminView = new AdminView();
            new AdminController(adminView);
            adminView.setVisible(true);
        } else {
            // Household -> Dashboard
            DashboardView dashboard = new DashboardView();
            new DashboardController(dashboard, user.getFullName(), user.getUserId());
            dashboard.setVisible(true);
        }
    }

    private void handleRegister() {
        String fullName = registerView.getFullName();
        String email = registerView.getEmail();
        String password = registerView.getPassword();
        String sizeText = registerView.getHouseholdSizeText();
        String state = registerView.getSelectedState();
        String baselineText = registerView.getBaselineUsageText();

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(registerView,
                    "Full name, email, and password are required.",
                    "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(registerView,
                    "Please enter a valid email address.",
                    "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int householdSize;
        try {
            householdSize = Integer.parseInt(sizeText);
            if (householdSize < 1) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(registerView,
                    "Household size must be a whole number (at least 1).",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double baselineUsage = 0;
        if (!baselineText.isEmpty()) {
            try {
                baselineUsage = Double.parseDouble(baselineText);
                if (baselineUsage < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(registerView,
                        "Last month's usage must be 0 or higher.",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        if (emailExists(email)) {
            JOptionPane.showMessageDialog(registerView,
                    "That email is already registered.",
                    "Duplicate Email", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User newUser = new User(0, fullName, email, password, DEFAULT_ROLE,
                householdSize, state, baselineUsage);

        if (insertUser(newUser)) {
            JOptionPane.showMessageDialog(registerView,
                    "Account created! You can now log in.",
                    "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            registerView.dispose();
            loginView.clearFields();
            loginView.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(registerView,
                    "Could not save account. Check your database connection.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---- Temporary direct SQL methods (swap with Aida's UserDAO once pushed) ----

    private User authenticateUser(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ? AND is_deleted = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getString("role"),
                            rs.getInt("household_size"),
                            rs.getString("state"),
                            rs.getDouble("baseline_usage")
                    );
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    private boolean emailExists(String email) {
        String sql = "SELECT user_id FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private boolean insertUser(User user) {
        String sql = "INSERT INTO users (full_name, email, password, role, household_size, state, baseline_usage) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword());
            stmt.setString(4, user.getRole());
            stmt.setInt(5, user.getHouseholdSize());
            stmt.setString(6, user.getState());
            stmt.setDouble(7, user.getBaselineUsage());
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}