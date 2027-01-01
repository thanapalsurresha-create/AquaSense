package com.aquasense.view;

import javax.swing.*;
import java.awt.*;
import com.aquasense.controller.AdminController;

public class AdminView extends JFrame {

    private static final long serialVersionUID = 1L;

    private JButton btnUserManagement;
    private JButton btnTariffManagement;
    private JButton btnLogout;

    public AdminView() {

        setTitle("AquaSense - Admin Dashboard"+(com.aquasense.dao.DBConnection.isDemoMode()?" [DEMO DATABASE]":""));
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.BG);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Theme.HEADER);
        headerPanel.setBorder(Theme.glowLine(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel titleLabel = new JLabel("AquaSense");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Administrator Dashboard");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Content Panel
        JPanel contentPanel = new JPanel(new BorderLayout(20, 30));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        JLabel welcomeLabel = new JLabel("Welcome, Administrator!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));

        contentPanel.add(welcomeLabel, BorderLayout.NORTH);

        // Menu Panel
        JPanel menuPanel = new JPanel(new GridLayout(1, 2, 25, 20));
        menuPanel.setOpaque(false);

        btnUserManagement = createMenuButton(
            "User Management",
            "Manage household accounts"
        );

        btnTariffManagement = createMenuButton(
            "Tariff Management",
            "Manage water tariff rates"
        );

        menuPanel.add(btnUserManagement);
        menuPanel.add(btnTariffManagement);

        contentPanel.add(menuPanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Bottom Panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);

        btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Arial", Font.BOLD, 15));
        btnLogout.setPreferredSize(new Dimension(120, 40));
        btnLogout.setBackground(new Color(190, 60, 60));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);

        bottomPanel.add(btnLogout);
        bottomPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 20, 20)
        );

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    // Create menu buttons
    private JButton createMenuButton(String title, String description) {

        JButton button = new JButton(
            "<html><center><h2>" + title +
            "</h2>" + description + "</center></html>"
        );

        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setBackground(Theme.SURFACE);
        button.setForeground(Theme.PRIMARY);
        button.setFocusPainted(false);

        button.setBorder(
            BorderFactory.createLineBorder(
                Theme.BORDER, 2
            )
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // Getter methods for Controller
    public JButton getBtnUserManagement() {
        return btnUserManagement;
    }

    public JButton getBtnTariffManagement() {
        return btnTariffManagement;
    }

    public JButton getBtnLogout() {
        return btnLogout;
    }

    // Temporary main method for independent testing
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            AdminView view = new AdminView();
            new AdminController(view);
            view.setVisible(true);
        });
    }
}
