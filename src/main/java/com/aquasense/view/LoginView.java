package com.aquasense.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Login screen for AquaSense users (Household and Admin). */
public class LoginView extends JFrame {
    private static final Color PRIMARY = Theme.PRIMARY;
    private static final Color BACKGROUND = Theme.BG;
    private static final Color TEXT_DARK = Theme.TEXT;
    private static final Color TEXT_GREY = Theme.TEXT_MUTED;
    private static final Color BORDER = Theme.BORDER;

    private final JTextField emailField = new JTextField();
    private final JLabel errorLabel = new JLabel(" ");
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton loginButton = new JButton("Login");
    private final JButton goRegisterButton = new JButton("Create new household account");

    public LoginView() {
        setTitle("AquaSense - Login"+(com.aquasense.dao.DBConnection.isDemoMode()?" [DEMO DATABASE]":""));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        setContentPane(buildContent());
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        // Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Theme.HEADER);
        header.setBorder(Theme.glowLine(BorderFactory.createEmptyBorder(22, 24, 22, 24)));

        JLabel title = new JLabel("AquaSense");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(0.5f);

        JLabel subtitle = new JLabel("Smart Water Usage & Bill Predictor");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(Theme.ACCENT);
        subtitle.setAlignmentX(0.5f);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        // Form card
        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setBackground(BACKGROUND);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.SURFACE);
        card.setPreferredSize(new Dimension(360, 290));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(24, 26, 24, 26)));

        JLabel heading = new JLabel("Sign In");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(TEXT_DARK);
        heading.setAlignmentX(0f);

        JLabel emailLabel = createLabel("Email  (example: user@aquasense.com)");
        JLabel passwordLabel = createLabel("Password");

        styleField(emailField);
        styleField(passwordField);

        loginButton.setBackground(PRIMARY);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        loginButton.setAlignmentX(0f);

        goRegisterButton.setBorderPainted(false);
        goRegisterButton.setContentAreaFilled(false);
        goRegisterButton.setForeground(PRIMARY);
        goRegisterButton.setFont(new Font("SansSerif", Font.PLAIN, 12));
        goRegisterButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        goRegisterButton.setHorizontalAlignment(SwingConstants.CENTER);
        goRegisterButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        goRegisterButton.setAlignmentX(0f);

        card.add(heading);
        card.add(Box.createVerticalStrut(16));
        card.add(emailLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(emailField);
        card.add(Box.createVerticalStrut(12));
        card.add(passwordLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(6));
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        errorLabel.setAlignmentX(0f);
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(10));
        card.add(goRegisterButton);

        centerWrap.add(card);

        root.add(header, BorderLayout.NORTH);
        root.add(centerWrap, BorderLayout.CENTER);
        return root;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT_GREY);
        label.setAlignmentX(0f);
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setAlignmentX(0f);
    }

    // Getters & Listeners for UserController
    public String getEmail() { return emailField.getText().trim(); }
    public String getPassword() { return new String(passwordField.getPassword()); }
    /** Red error text under the password box (" " to clear it). */
    public void setErrorText(String text) {
        errorLabel.setText(text.isEmpty() ? " " : "<html><body style='width:250px'>" + text + "</body></html>");
    }
    public void clearFields() {
        emailField.setText("");
        passwordField.setText("");
    }

    public void addLoginListener(ActionListener l) {
        loginButton.addActionListener(l);
        passwordField.addActionListener(l);   // pressing Enter also logs in
    }
    public void addGoRegisterListener(ActionListener l) { goRegisterButton.addActionListener(l); }
    
}