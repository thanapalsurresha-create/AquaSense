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
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Registration screen for creating a new household account in AquaSense. */
public class RegisterView extends JFrame {
    private static final Color PRIMARY = new Color(14, 116, 144);
    private static final Color BACKGROUND = new Color(240, 249, 255);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_GREY = new Color(100, 116, 139);
    private static final Color BORDER = new Color(226, 232, 240);

    private static final String[] STATES = {
        "Melaka", "Selangor", "Johor", "Kuala Lumpur", "Pulau Pinang",
        "Perak", "Negeri Sembilan", "Pahang", "Kedah", "Kelantan",
        "Terengganu", "Perlis", "Sabah", "Sarawak", "Putrajaya", "Labuan"
    };

    private final JTextField fullNameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JTextField householdSizeField = new JTextField("1");
    private final JComboBox<String> stateCombo = new JComboBox<>(STATES);
    private final JTextField baselineUsageField = new JTextField("0");
    private final javax.swing.JComboBox<String> usageMonthCombo = new javax.swing.JComboBox<>();
    private final JButton registerButton = new JButton("Register");
    private final JButton backLoginButton = new JButton("Already have an account? Back to Login");

    public RegisterView() {
        setTitle("AquaSense - Register Household");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 680);
        setLocationRelativeTo(null);
        setResizable(false);
        setContentPane(buildContent());
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel title = new JLabel("Create Household Account", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setBackground(BACKGROUND);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(380, 480));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(20, 26, 20, 26)));

        JLabel heading = new JLabel("Household Details");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        heading.setForeground(TEXT_DARK);
        heading.setAlignmentX(0f);

        styleField(fullNameField);
        styleField(emailField);
        styleField(passwordField);
        styleField(householdSizeField);
        stateCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        stateCombo.setAlignmentX(0f);
        styleField(baselineUsageField);

        registerButton.setBackground(PRIMARY);
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        registerButton.setFocusPainted(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        registerButton.setAlignmentX(0f);

        backLoginButton.setBorderPainted(false);
        backLoginButton.setContentAreaFilled(false);
        backLoginButton.setForeground(PRIMARY);
        backLoginButton.setFont(new Font("SansSerif", Font.PLAIN, 12));
        backLoginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLoginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        backLoginButton.setAlignmentX(0f);

        card.add(heading);
        card.add(Box.createVerticalStrut(12));
        addField(card, "Full Name / Family Name", fullNameField);
        addField(card, "Email", emailField);
        addField(card, "Password", passwordField);
        addField(card, "Household Size (Number of People)", householdSizeField);

        JLabel stateLabel = createLabel("State");
        card.add(stateLabel);
        card.add(Box.createVerticalStrut(3));
        card.add(stateCombo);
        card.add(Box.createVerticalStrut(10));

        // pick which month the usage is for, then type the usage
        card.add(createLabel("Previous Month's Usage (m³) - optional"));
        card.add(Box.createVerticalStrut(3));
        java.time.format.DateTimeFormatter fmt =
                java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale.ENGLISH);
        for (int i = 1; i <= 12; i++) {
            usageMonthCombo.addItem(java.time.YearMonth.now().minusMonths(i).format(fmt));
        }
        usageMonthCombo.setToolTipText("Which month is this usage for? (from your last water bill)");
        baselineUsageField.setToolTipText("Example: 23  (look at your last water bill)");
        JPanel usageRow = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        usageRow.setOpaque(false);
        usageRow.setAlignmentX(0f);
        usageRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        usageRow.add(usageMonthCombo);
        usageRow.add(baselineUsageField);
        card.add(usageRow);
        JLabel usageHint = new JLabel("Choose the month, then type the m³ from that bill (e.g. 23).");
        usageHint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        usageHint.setForeground(TEXT_GREY);
        usageHint.setAlignmentX(0f);
        card.add(Box.createVerticalStrut(3));
        card.add(usageHint);
        card.add(Box.createVerticalStrut(10));
        card.add(Box.createVerticalStrut(8));
        card.add(registerButton);
        card.add(Box.createVerticalStrut(6));
        card.add(backLoginButton);

        centerWrap.add(card);

        root.add(header, BorderLayout.NORTH);
        root.add(centerWrap, BorderLayout.CENTER);
        return root;
    }

    private void addField(JPanel panel, String labelText, JTextField field) {
        panel.add(createLabel(labelText));
        panel.add(Box.createVerticalStrut(3));
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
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
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        field.setAlignmentX(0f);
    }

    // Getters & Listeners for UserController
    public String getFullName() { return fullNameField.getText().trim(); }
    public String getEmail() { return emailField.getText().trim(); }
    public String getPassword() { return new String(passwordField.getPassword()); }
    public String getHouseholdSizeText() { return householdSizeField.getText().trim(); }
    public String getSelectedState() { return (String) stateCombo.getSelectedItem(); }
    public String getBaselineUsageText() { return baselineUsageField.getText().trim(); }
    public String getUsageMonth() { return (String) usageMonthCombo.getSelectedItem(); }

    public void addRegisterListener(ActionListener l) { registerButton.addActionListener(l); }
    public void addBackLoginListener(ActionListener l) { backLoginButton.addActionListener(l); }
}