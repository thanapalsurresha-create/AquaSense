package com.aquasense.controller;

import com.aquasense.dao.UserDAO;
import com.aquasense.model.User;
import com.aquasense.view.ProfileView;
import java.sql.SQLException;

/**
 * Controls the Profile screen: loads the user's details with UserDAO,
 * checks the input, and saves changes with UserDAO.updateProfile().
 */
public class ProfileController {
    private final ProfileView view;
    private final int userId;
    private final UserDAO userDAO = new UserDAO();
    private User user;

    public ProfileController(ProfileView view, int userId) {
        this.view = view;
        this.userId = userId;
        view.addSaveListener(e -> saveProfile());
        view.addBackListener(e -> view.dispose());
        loadProfile();
    }

    /** Puts the user's current details into the form. */
    private void loadProfile() {
        try {
            user = userDAO.findById(userId);
            if (user == null) {
                view.showError("User not found.");
                return;
            }
            view.setFormValues(user.getFullName(), user.getEmail(), user.getHouseholdSize(),
                    user.getState(), user.getBaselineUsage());
            view.setBaselineMonth(user.getBaselineMonth());
        } catch (SQLException ex) {
            view.showError("Could not load your profile.\nPlease make sure MySQL (XAMPP) is running.\n\n"
                    + ex.getMessage());
        }
    }

    /** Checks the form and saves it to the database. */
    private void saveProfile() {
        if (user == null) {
            return;
        }
        String name = view.getFullName();
        String email = view.getEmail();

        if (name.isEmpty() || email.isEmpty()) {
            view.showWarning("Full name and email are required.");
            return;
        }
        if (name.length()>100 || email.length()>100 || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            view.showWarning("Please enter a valid email address.");
            return;
        }

        int householdSize;
        try {
            householdSize = Integer.parseInt(view.getHouseholdSizeText());
            if (householdSize < 1) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            view.showWarning("Household size must be a whole number (at least 1).");
            return;
        }

        double baseline;
        try {
            baseline = view.getBaselineText().isEmpty() ? 0 : Double.parseDouble(view.getBaselineText());
            if (!Double.isFinite(baseline) || baseline < 0 || baseline > 99999999.99) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            view.showWarning("Last month usage must be a number, 0 or higher (example: 23).");
            return;
        }

        try {
            // a changed email must not belong to another account
            if (!email.equalsIgnoreCase(user.getEmail()) && userDAO.emailExists(email)) {
                view.showWarning("That email is already used by another account.");
                return;
            }

            if (!java.util.Objects.equals(user.getState(),view.getSelectedState()) && new com.aquasense.dao.ReadingDAO().hasHistory(userId)) {
                view.showWarning("State cannot change after meter readings exist. Existing records belong to this meter and state."); return;
            }
            java.time.YearMonth month=null;
            String monthText=view.getBaselineMonthText();
            String usageText=view.getBaselineText().trim();
            if(!monthText.isEmpty() || !usageText.isEmpty()) {
                if(monthText.isEmpty() || usageText.isEmpty()){view.showWarning("Enter both the baseline amount and completed month, or leave both blank."); return;}
                try { month=java.time.YearMonth.parse(monthText); if(!month.isBefore(java.time.YearMonth.now())) throw new IllegalArgumentException(); }
                catch(Exception ex) {view.showWarning("Enter a completed month in YYYY-MM format.");return;}
            } else if(user.getBaselineMonth()==null) {
                // Preserve unknown legacy amounts unless the user explicitly enters a dated baseline.
                baseline=user.getBaselineUsage();
            }
            user.setBaselineMonth(month);
            user.setFullName(name);
            user.setEmail(email);
            user.setHouseholdSize(householdSize);
            user.setState(view.getSelectedState());
            user.setBaselineUsage(baseline);

            if (userDAO.updateProfile(user)) {
                view.showMessage("Profile updated successfully.");
                view.dispose();   // dashboard refreshes with the new details
            } else {
                view.showError("Profile was not updated. Please try again.");
            }
        } catch (SQLException ex) {
            view.showError("Could not save your profile.\n\n" + ex.getMessage());
        }
    }
}
