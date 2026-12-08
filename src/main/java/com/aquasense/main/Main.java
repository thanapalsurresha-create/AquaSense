package com.aquasense.main;

import com.aquasense.controller.DashboardController;
import com.aquasense.view.DashboardView;
import javax.swing.SwingUtilities;

/** Starting point of AquaSense. (Later: open LoginView first.) */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DashboardView view = new DashboardView();
            new DashboardController(view, "Demo Household");
            view.setVisible(true);
        });
    }
}