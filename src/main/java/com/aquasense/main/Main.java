package com.aquasense.main;

import com.aquasense.controller.UserController;
import com.aquasense.view.LoginView;
import java.awt.Color;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Starting point of AquaSense: sets the modern look, then opens the Login screen. */
public class Main {
    public static void main(String[] args) {
        if(java.util.Arrays.asList(args).contains("--demo")) com.aquasense.dao.DBConnection.enableDemoMode();
        applyModernLook();
        SwingUtilities.invokeLater(() -> {
            try {
                if(com.aquasense.dao.DBConnection.isDemoMode()) com.aquasense.dao.DemoDataSetup.ensure();
                com.aquasense.dao.SchemaMigration.ensure();
            } catch (java.sql.SQLException ex) {
                javax.swing.JOptionPane.showMessageDialog(null, "Database upgrade failed. Start MySQL and check database setup.\n"+ex.getMessage());
                return;
            }
            LoginView loginView = new LoginView();
            new UserController(loginView);
            loginView.setVisible(true);
        });
    }

    /**
     * Uses FlatLaf (flat, modern style) for every screen.
     * If the library is missing, the app still runs with the normal Java look.
     */
    private static void applyModernLook() {
        try {
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
            UIManager.put("Button.arc", 12);                 // rounded buttons
            UIManager.put("Component.arc", 10);              // rounded combo boxes, spinners
            UIManager.put("TextComponent.arc", 10);          // rounded text boxes
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.focusColor", new Color(34, 211, 238));
            UIManager.put("Component.accentColor", new Color(34, 211, 238));
            // futuristic dark theme: deep navy surfaces, neon cyan accents
            UIManager.put("Panel.background", new Color(6, 11, 25));
            UIManager.put("OptionPane.background", new Color(13, 22, 42));
            UIManager.put("TextComponent.background", new Color(9, 16, 34));
            UIManager.put("TextField.background", new Color(9, 16, 34));
            UIManager.put("PasswordField.background", new Color(9, 16, 34));
            UIManager.put("ComboBox.background", new Color(9, 16, 34));
            UIManager.put("Table.background", new Color(13, 22, 42));
            UIManager.put("Table.alternateRowColor", new Color(16, 27, 50));
            UIManager.put("Table.gridColor", new Color(30, 64, 99));
            UIManager.put("Component.borderColor", new Color(30, 64, 99));
            UIManager.put("Button.background", new Color(20, 34, 62));
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.rowHeight", 30);
            UIManager.put("Table.selectionBackground", new Color(8, 145, 178));
            UIManager.put("Table.selectionForeground", Color.WHITE);
            UIManager.put("TableHeader.background", new Color(9, 16, 34));
            UIManager.put("TableHeader.separatorColor", new Color(30, 64, 99));
            UIManager.put("TableHeader.bottomSeparatorColor", new Color(34, 211, 238));
            UIManager.put("TableHeader.foreground", Color.WHITE);
            UIManager.put("TableHeader.height", 32);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("OptionPane.buttonAreaBorder", javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatDarkLaf");
        } catch (Exception | Error e) {
            System.out.println("FlatLaf not found, using the default look: " + e.getMessage());
        }
    }
}
