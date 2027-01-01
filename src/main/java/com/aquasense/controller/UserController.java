package com.aquasense.controller;

import com.aquasense.dao.UserDAO;
import com.aquasense.model.User;
import com.aquasense.view.AdminView;
import com.aquasense.view.DashboardView;
import com.aquasense.view.LoginView;
import com.aquasense.view.RegisterView;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Controls LoginView and RegisterView, validates user input,
 * and opens DashboardView after a successful login.
 */
public class UserController {
    private static final String DEFAULT_ROLE = "HOUSEHOLD";

    private final UserDAO userDAO = new UserDAO();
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

        loginView.setErrorText("");
        if (email.isEmpty() || password.isEmpty()) {
            showLoginError("Please enter both email and password.", "Missing Input");
            return;
        }

        if (!isValidEmail(email)) {
            showLoginError("\"" + email + "\" is not a valid email. Example: user@aquasense.com",
                    "Wrong Email Format");
            return;
        }

        User user = authenticateUser(email, password);
        if (user == null) {
            String reason;
            try {
                reason = userDAO.emailExists(email)
                        ? "Wrong password, or this account has been deactivated."
                        : "No account found for " + email + ". Please register first.";
            } catch (SQLException ex) {
                reason = "Cannot connect to the database. Please make sure MySQL (XAMPP) is running.";
            }
            showLoginError(reason, "Login Failed");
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

    /** Simple email check: something@something.something */
    private static boolean isValidEmail(String email) {
        return email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    }

    private void showLoginError(String message, String title) {
        loginView.setErrorText(message);
        JOptionPane.showMessageDialog(loginView, message, title, JOptionPane.WARNING_MESSAGE);
    }

    private void handleRegister() {
        String fullName = registerView.getFullName();
        String email = registerView.getEmail();
        String password = registerView.getPassword();
        String sizeText = registerView.getHouseholdSizeText();
        String state = registerView.getSelectedState();
        String baselineText = registerView.getBaselineUsageText();

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || fullName.length()>100 || email.length()>100 || password.length()>255) {
            JOptionPane.showMessageDialog(registerView,
                    "Full name, email and password are required (name/email max 100 characters, password max 255).",
                    "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!isValidEmail(email)) {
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
                if (!Double.isFinite(baselineUsage) || baselineUsage < 0 || baselineUsage > 99999999.99) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(registerView,
                        "Usage for " + registerView.getUsageMonth()
                        + " must be a number, 0 or higher (example: 23).",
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
        if (!baselineText.isEmpty()) newUser.setBaselineMonth(java.time.YearMonth.parse(registerView.getUsageMonth(),java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy",java.util.Locale.ENGLISH)));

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

    // ---- Database access through Aida's UserDAO ----

    private User authenticateUser(String email, String password) {
        try {
            return userDAO.login(email, password);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(loginView,
                    "Cannot connect to the database. Please make sure MySQL (XAMPP) is running.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private boolean emailExists(String email) {
        try {
            return userDAO.emailExists(email);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private boolean insertUser(User user) {
        try {
            return userDAO.register(user);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}