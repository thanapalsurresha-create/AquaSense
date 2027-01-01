package com.aquasense.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Profile screen: the household can view and edit their own details.
 * VIEW only: it shows the form and exposes the buttons. Logic is in ProfileController.
 */
public class ProfileView extends JFrame {
    private static final Color PRIMARY = Theme.PRIMARY;
    private static final Color BACKGROUND = Theme.BG;

    /** Same state list as the Register screen. */
    public static final String[] STATES = {
        "Melaka", "Selangor", "Johor", "Kuala Lumpur", "Pulau Pinang",
        "Perak", "Negeri Sembilan", "Pahang", "Kedah", "Kelantan",
        "Terengganu", "Perlis", "Sabah", "Sarawak", "Putrajaya", "Labuan"
    };

    private final JTextField nameField = new JTextField(22);
    private final JTextField emailField = new JTextField(22);
    private final JTextField householdField = new JTextField(22);
    private final JComboBox<String> stateBox = new JComboBox<>(STATES);
    /** Dropdown of common amounts; the user can also type their own number. */
    private final javax.swing.JComboBox<String> baselineField = new javax.swing.JComboBox<>(
            new String[] {"0", "5", "10", "15", "20", "23", "25", "30", "35", "40", "45", "50", "60"});
    private final JTextField baselineMonthField = new JTextField();
    private final JButton saveButton = createButton("Save Changes", PRIMARY, Color.WHITE);
    private final JButton backButton = createButton("Back", Theme.SURFACE_2, PRIMARY);

    public ProfileView() {
        setTitle("AquaSense - My Profile");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(560, 510);
        setLocationRelativeTo(null);
        setContentPane(buildContent());
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER);
        header.setBorder(Theme.glowLine(BorderFactory.createEmptyBorder(14, 20, 14, 20)));
        JLabel title = new JLabel("My Profile");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.SURFACE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(16, 16, 8, 16),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, c, 0, "Full Name:", nameField);
        addRow(form, c, 1, "Email:", emailField);
        addRow(form, c, 2, "Household Size:", householdField);
        addRow(form, c, 3, "State:", stateBox);
        baselineField.setEditable(true);
        baselineField.setToolTipText("Pick from the list or type your own number, e.g. 23");
        String lastMonth = java.time.YearMonth.now().minusMonths(1).format(
                java.time.format.DateTimeFormatter.ofPattern("MMM yyyy", java.util.Locale.ENGLISH));
        addRow(form, c, 4, "Baseline usage (m³):", baselineField);
        addRow(form,c,5,"Baseline month (YYYY-MM):",baselineMonthField);
        baselineMonthField.setToolTipText("Completed bill month. Leave both baseline fields blank if unknown.");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        buttons.add(backButton);
        buttons.add(saveButton);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));
        center.add(form, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        return root;
    }

    private void addRow(JPanel form, GridBagConstraints c, int row, String label,
                        java.awt.Component field) {
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        form.add(l, c);
        c.gridx = 1;
        c.weightx = 1;
        form.add(field, c);
    }

    private static JButton createButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(140, 36));
        button.setFocusPainted(false);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // ------------------------------------------------- methods for the controller

    public String getBaselineMonthText() { return baselineMonthField.getText().trim(); }
    public void setBaselineMonth(java.time.YearMonth month) {
        baselineMonthField.setText(month==null?"":month.toString());
        if(month==null) baselineField.setSelectedItem("");
    }
    public void setFormValues(String name, String email, int householdSize, String state, double baseline) {
        nameField.setText(name);
        emailField.setText(email);
        householdField.setText(String.valueOf(householdSize));
        stateBox.setSelectedItem(state);
        String value = (baseline == Math.floor(baseline))
                ? String.valueOf((int) baseline) : String.valueOf(baseline);
        baselineField.setSelectedItem(value);
    }

    public String getFullName() { return nameField.getText().trim(); }
    public String getEmail() { return emailField.getText().trim(); }
    public String getHouseholdSizeText() { return householdField.getText().trim(); }
    public String getSelectedState() { return (String) stateBox.getSelectedItem(); }
    public String getBaselineText() {
        Object value = baselineField.getEditor().getItem();
        return value == null ? "" : value.toString().trim();
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Profile", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.WARNING_MESSAGE);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void addSaveListener(ActionListener l) { saveButton.addActionListener(l); }
    public void addBackListener(ActionListener l) { backButton.addActionListener(l); }
}
