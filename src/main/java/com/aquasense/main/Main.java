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
        applyModernLook();
        SwingUtilities.invokeLater(() -> {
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
            UIManager.put("Component.focusColor", new Color(14, 116, 144));
            UIManager.put("Component.accentColor", new Color(14, 116, 144));
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.rowHeight", 30);
            UIManager.put("Table.selectionBackground", new Color(207, 250, 254));
            UIManager.put("Table.selectionForeground", new Color(8, 51, 68));
            UIManager.put("TableHeader.background", new Color(14, 116, 144));
            UIManager.put("TableHeader.foreground", Color.WHITE);
            UIManager.put("TableHeader.height", 32);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("OptionPane.buttonAreaBorder", javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception | Error e) {
            System.out.println("FlatLaf not found, using the default look: " + e.getMessage());
        }
    }
}
