package com.aquasense.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Main Dashboard screen shown to the household after login.
 * VIEW only: it displays values and exposes buttons. All logic is in DashboardController.
 */
public class DashboardView extends JFrame {
    private static final Color PRIMARY = new Color(14, 116, 144);
    private static final Color BACKGROUND = new Color(240, 249, 255);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_GREY = new Color(100, 116, 139);
    private static final Color BORDER = new Color(226, 232, 240);

    private final JLabel welcomeLabel = new JLabel();
    private final JLabel usageValue = new JLabel("-");
    private final JLabel billValue = new JLabel("-");
    private final JLabel projectedValue = new JLabel("-");
    private final JLabel projectedBillLabel = new JLabel(" ");
    private final JLabel compareValue = new JLabel("-");
    private final JLabel lastMonthLabel = new JLabel(" ");
    private final JLabel usageNoteLabel = new JLabel("so far");
    private final JLabel billNoteLabel = new JLabel("based on tiered rates");
    private final JLabel usageTitle = new JLabel("Usage This Month");
    private final JLabel billTitle = new JLabel("Estimated Bill So Far");
    private final JLabel projectedTitle = new JLabel("Projected Month-End");
    private final JLabel compareTitle = new JLabel("vs Last Month");
    private final JLabel dateLabel = new JLabel();
    private final JLabel alertLabel = new JLabel();
    private final JPanel alertPanel = new JPanel(new BorderLayout());
    private final JPanel chartArea = new JPanel(new BorderLayout());

    private final JButton dashboardButton = createMenuButton("Dashboard");
    private final JButton readingsButton = createMenuButton("Meter Readings");
    private final JButton chartsButton = createMenuButton("Usage Charts");
    private final JButton breakdownButton = createMenuButton("Bill Calculation");
    private final JButton alertsButton = createMenuButton("Alert History");
    private final JButton reportButton = createMenuButton("PDF Report");
    private final JButton profileButton = createMenuButton("Profile");
    private final JButton helpButton = createMenuButton("How to Use");
    private final JButton logoutButton = createMenuButton("Logout");

    private static final Color SIDEBAR = new Color(8, 51, 68);

    public DashboardView() {
        setTitle("AquaSense - Smart Water Usage & Bill Predictor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setContentPane(buildContent());
    }

    // ------------------------------------------------------------------ layout

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildMenu(), BorderLayout.WEST);
        root.add(buildMain(), BorderLayout.CENTER);
        return root;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("AquaSense");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        welcomeLabel.setForeground(new Color(207, 250, 254));
        welcomeLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        header.add(title, BorderLayout.WEST);
        dateLabel.setForeground(new Color(207, 250, 254));
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel right = new JPanel(new GridLayout(2, 1));
        right.setOpaque(false);
        welcomeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        right.add(welcomeLabel);
        right.add(dateLabel);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(SIDEBAR);
        menu.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));
        JLabel menuTitle = new JLabel("MENU");
        menuTitle.setForeground(new Color(103, 232, 249));
        menuTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        menuTitle.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 0));
        menuTitle.setAlignmentX(0f);
        menu.add(menuTitle);
        JButton[] buttons = {dashboardButton, readingsButton, breakdownButton, chartsButton, alertsButton,
                             reportButton, profileButton, helpButton};
        for (JButton button : buttons) {
            menu.add(button);
            menu.add(Box.createVerticalStrut(4));
        }
        // the page you are on is highlighted
        dashboardButton.setBackground(new Color(14, 116, 144));
        dashboardButton.setForeground(Color.WHITE);

        menu.add(Box.createVerticalGlue());
        logoutButton.setForeground(new Color(253, 164, 175));
        menu.add(logoutButton);
        return menu;
    }

    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout(0, 14));
        main.setBackground(BACKGROUND);
        main.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // alert banner (hidden until showAlert is called)
        alertPanel.setBackground(new Color(254, 226, 226));
        alertPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(239, 68, 68)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        alertLabel.setForeground(new Color(153, 27, 27));
        alertLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        alertPanel.add(alertLabel, BorderLayout.CENTER);
        alertPanel.setVisible(false);

        // 4 summary cards
        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setOpaque(false);
        cards.add(createCard(usageTitle, usageValue, usageNoteLabel));
        cards.add(createCard(billTitle, billValue, billNoteLabel));
        cards.add(createCard(projectedTitle, projectedValue, projectedBillLabel));
        cards.add(createCard(compareTitle, compareValue, lastMonthLabel));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(alertPanel, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);

        // chart area (the JFreeChart panel is placed here later)
        chartArea.setBackground(Color.WHITE);
        chartArea.setBorder(BorderFactory.createLineBorder(BORDER));
        JLabel placeholder = new JLabel("Monthly usage chart will appear here", SwingConstants.CENTER);
        placeholder.setForeground(TEXT_GREY);
        chartArea.add(placeholder, BorderLayout.CENTER);

        main.add(top, BorderLayout.NORTH);
        main.add(chartArea, BorderLayout.CENTER);
        return main;
    }

    private JPanel createCard(JLabel titleLabel, JLabel value, JLabel subtitle) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        // rounded card with a teal accent line on top (FlatLaf style)
        card.putClientProperty("FlatLaf.style", "arc: 16");
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createMatteBorder(4, 0, 0, 0, new Color(34, 211, 238))),
                BorderFactory.createEmptyBorder(12, 14, 14, 14)));
        titleLabel.setForeground(TEXT_GREY);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        value.setForeground(TEXT_DARK);
        value.setFont(new Font("SansSerif", Font.BOLD, 24));
        subtitle.setForeground(TEXT_GREY);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(value);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        return card;
    }

    private static JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        Dimension size = new Dimension(180, 40);
        button.setMaximumSize(size);
        button.setPreferredSize(size);
        button.setAlignmentX(0f);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        button.setBackground(SIDEBAR);
        button.setForeground(new Color(226, 244, 248));
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.putClientProperty("JButton.buttonType", "roundRect");
        final Color normal = SIDEBAR, hover = new Color(21, 94, 117);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (button.getBackground().equals(normal)) button.setBackground(hover);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                if (button.getBackground().equals(hover)) button.setBackground(normal);
            }
        });
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // ------------------------------------------------- methods for the controller

    public void setWelcomeName(String name) {
        welcomeLabel.setText("Welcome, " + name);
    }

    /** Today's date and current month in the header, e.g. "Today: Tue, 29 Dec 2026". */
    public void setTodayText(String text) {
        dateLabel.setText(text);
    }

    /** Card titles with the real month names, e.g. "Usage - December 2026". */
    public void setCardTitles(String usage, String bill, String projected, String compare) {
        usageTitle.setText(usage);
        billTitle.setText(bill);
        projectedTitle.setText(projected);
        compareTitle.setText(compare);
    }

    public void setUsageThisMonth(double m3) {
        usageValue.setText(String.format("%.1f m³", m3));
    }

    /** Small grey text under "Usage This Month", e.g. "so far (up to 3 Dec)". */
    public void setUsageNote(String text) {
        usageNoteLabel.setText(text);
    }

    /** Small grey text under "Estimated Bill So Far", e.g. "Melaka tiered rates". */
    public void setBillNote(String text) {
        billNoteLabel.setText(text);
    }

    public void showError(String message) {
        javax.swing.JOptionPane.showMessageDialog(this, message, "Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
    }

    public void setBillSoFar(double rm) {
        billValue.setText(String.format("RM %.2f", rm));
    }

    public void setProjection(double projectedM3, double projectedBillRm) {
        projectedValue.setText(String.format("%.1f m³", projectedM3));
        projectedBillLabel.setText(String.format("est. bill RM %.2f", projectedBillRm));
    }

    public void setComparison(double percentChange, double lastMonthM3) {
        String arrow = percentChange >= 0 ? "▲" : "▼";
        compareValue.setText(String.format("%s %.0f%%", arrow, Math.abs(percentChange)));
        compareValue.setForeground(percentChange > 0 ? new Color(220, 38, 38) : new Color(22, 163, 74));
        lastMonthLabel.setText(String.format("last month %.1f m³", lastMonthM3));
    }

    /** Used when there is no reading this month yet, so a comparison is not possible. */
    public void setComparisonUnavailable(double lastMonthM3) {
        compareValue.setText("–");
        compareValue.setForeground(new Color(100, 116, 139));
        lastMonthLabel.setText(String.format("last month %.1f m³", lastMonthM3));
    }

    /** Shows the step-by-step guide for new users. */
    public void showHelp() {
        String guide = "<html><body style='width:380px'>"
            + "<h2>How to use AquaSense</h2>"
            + "<b>1. Add your meter readings</b><br>"
            + "Click <b>Meter Readings</b>, type the date and the number on your water meter, "
            + "then click <b>Add Reading</b>. Add one reading at the start of the month, "
            + "then add more during the month (for example every week).<br><br>"
            + "<b>2. Check your dashboard</b><br>"
            + "The Dashboard shows how much water you used this month, your bill so far, "
            + "and the <b>projected</b> usage and bill at month end.<br><br>"
            + "Click <b>Bill Calculation</b> to see step by step how your bill is worked out.<br><br>"
            + "<b>3. Watch for alerts</b><br>"
            + "If your projected usage is more than 30% above last month, a red alert appears. "
            + "Check for leaks or wastage. Past alerts are in <b>Alert History</b>.<br><br>"
            + "<b>4. See your trend</b><br>"
            + "<b>Usage Charts</b> shows your monthly usage as a line or bar chart.<br><br>"
            + "<b>5. Get a report</b><br>"
            + "<b>PDF Report</b> shows a monthly summary and lets you save it as a PDF.<br><br>"
            + "<b>6. Keep your profile updated</b><br>"
            + "<b>Profile</b> lets you change your name, household size and state "
            + "(your state decides the water tariff)."
            + "</body></html>";
        javax.swing.JOptionPane.showMessageDialog(this, guide, "How to Use AquaSense",
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    public void showAlert(String message) {
        alertLabel.setText("<html>⚠ " + message + "</html>");
        alertPanel.setVisible(true);
    }

    public void hideAlert() {
        alertPanel.setVisible(false);
    }

    /** Puts a chart (e.g. a JFreeChart ChartPanel) into the chart area. */
    public void setChart(JPanel chartPanel) {
        chartArea.removeAll();
        chartArea.add(chartPanel, BorderLayout.CENTER);
        chartArea.revalidate();
        chartArea.repaint();
    }

    public void addDashboardListener(ActionListener l) { dashboardButton.addActionListener(l); }
    public void addReadingsListener(ActionListener l) { readingsButton.addActionListener(l); }
    public void addChartsListener(ActionListener l) { chartsButton.addActionListener(l); }
    public void addBreakdownListener(ActionListener l) { breakdownButton.addActionListener(l); }
    public void addAlertsListener(ActionListener l) { alertsButton.addActionListener(l); }
    public void addReportListener(ActionListener l) { reportButton.addActionListener(l); }
    public void addProfileListener(ActionListener l) { profileButton.addActionListener(l); }
    public void addHelpListener(ActionListener l) { helpButton.addActionListener(l); }
    public void addLogoutListener(ActionListener l) { logoutButton.addActionListener(l); }
}
