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
    private static final Color PRIMARY = Theme.PRIMARY;
    private static final Color BACKGROUND = Theme.BG;
    private static final Color TEXT_DARK = Theme.TEXT;
    private static final Color TEXT_GREY = Theme.TEXT_MUTED;
    private static final Color BORDER = Theme.BORDER;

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

    private static final Color SIDEBAR = Theme.SIDEBAR;

    // smart insights
    private final JPanel reminderPanel = new JPanel(new BorderLayout());
    private final JLabel reminderLabel = new JLabel();
    private final JLabel lcdValue = new JLabel("-");
    private final JLabel lcdNote = new JLabel(" ");
    private final JLabel targetValue = new JLabel("-");
    private final JLabel targetNote = new JLabel(" ");
    private final javax.swing.JProgressBar targetBar = new javax.swing.JProgressBar(0, 100);
    private final JButton setTargetButton = new JButton("Set target");
    private final JLabel leakValue = new JLabel("-");
    private final JLabel leakNote = new JLabel(" ");
    private final JLabel tipsLabel = new JLabel(" ");

    private final javax.swing.JComboBox<String> monthCombo = new javax.swing.JComboBox<>();
    private final JLabel monthHint = new JLabel();
    private boolean fillingMonths = false;

    public DashboardView() {
        setTitle("AquaSense - Smart Water Usage & Bill Predictor"+(com.aquasense.dao.DBConnection.isDemoMode()?" [DEMO DATABASE]":""));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 800);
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
        header.setBackground(Theme.HEADER);
        header.setBorder(Theme.glowLine(BorderFactory.createEmptyBorder(14, 20, 14, 20)));
        JLabel title = new JLabel("AquaSense");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        welcomeLabel.setForeground(Theme.TEXT);
        welcomeLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        header.add(title, BorderLayout.WEST);
        dateLabel.setForeground(Theme.ACCENT);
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
        menuTitle.setForeground(Theme.ACCENT);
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
        dashboardButton.setBackground(Theme.PRIMARY);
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
        alertPanel.setBackground(Theme.DANGER_BG);
        alertPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.DANGER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        alertLabel.setForeground(Theme.DANGER_TEXT);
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

        // month chooser: the 4 cards can show any month that has readings
        JPanel monthBar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        monthBar.setOpaque(false);
        JLabel monthLabel = new JLabel("Show month:");
        monthLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        monthLabel.setForeground(TEXT_DARK);
        monthCombo.setPreferredSize(new Dimension(170, 30));
        monthCombo.setToolTipText("Choose a month to see its usage and bill");
        monthHint.setForeground(TEXT_GREY);
        monthHint.setFont(new Font("SansSerif", Font.ITALIC, 12));
        monthBar.add(monthLabel);
        monthBar.add(monthCombo);
        monthBar.add(monthHint);

        // reading reminder banner (amber, hidden until needed)
        reminderPanel.setBackground(new Color(51, 38, 8));
        reminderPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(251, 191, 36)),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        reminderLabel.setForeground(new Color(253, 230, 138));
        reminderLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        reminderPanel.add(reminderLabel, BorderLayout.CENTER);
        reminderPanel.setVisible(false);

        JPanel banners = new JPanel();
        banners.setLayout(new BoxLayout(banners, BoxLayout.Y_AXIS));
        banners.setOpaque(false);
        banners.add(alertPanel);
        banners.add(Box.createVerticalStrut(6));
        banners.add(reminderPanel);

        // smart insights: litres per person, monthly target, leak check
        JPanel insights = new JPanel(new GridLayout(1, 3, 12, 0));
        insights.setOpaque(false);
        insights.add(createInsight("Per Person per Day", lcdValue, lcdNote, null));
        targetBar.setStringPainted(false);
        targetBar.setForeground(Theme.ACCENT);
        targetBar.setBackground(Theme.BG);
        targetBar.setPreferredSize(new Dimension(100, 6));
        JPanel targetBottom = new JPanel(new BorderLayout(8, 0));
        targetBottom.setOpaque(false);
        targetBottom.add(targetBar, BorderLayout.CENTER);
        setTargetButton.setFont(new Font("SansSerif", Font.PLAIN, 11));
        setTargetButton.setMargin(new java.awt.Insets(1, 8, 1, 8));
        targetBottom.add(setTargetButton, BorderLayout.EAST);
        insights.add(createInsight("Monthly Target", targetValue, targetNote, targetBottom));
        insights.add(createInsight("Leak Check", leakValue, leakNote, null));

        tipsLabel.setForeground(Theme.TEXT_MUTED);
        tipsLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel cardsAndInsights = new JPanel(new BorderLayout(0, 10));
        cardsAndInsights.setOpaque(false);
        cardsAndInsights.add(cards, BorderLayout.NORTH);
        cardsAndInsights.add(insights, BorderLayout.CENTER);
        cardsAndInsights.add(tipsLabel, BorderLayout.SOUTH);

        JPanel alertAndCards = new JPanel(new BorderLayout(0, 12));
        alertAndCards.setOpaque(false);
        alertAndCards.add(banners, BorderLayout.NORTH);
        alertAndCards.add(cardsAndInsights, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(monthBar, BorderLayout.NORTH);
        top.add(alertAndCards, BorderLayout.CENTER);

        // chart area (the JFreeChart panel is placed here later)
        chartArea.setBackground(Theme.SURFACE);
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
        card.setBackground(Theme.SURFACE);
        // rounded card with a teal accent line on top (FlatLaf style)
        card.putClientProperty("FlatLaf.style", "arc: 16");
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createMatteBorder(4, 0, 0, 0, Theme.ACCENT)),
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
        final Color normal = SIDEBAR, hover = Theme.SURFACE_2;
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

    /** Small card for the Smart Insights row. */
    private JPanel createInsight(String title, JLabel value, JLabel note, JPanel bottom) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createMatteBorder(0, 3, 0, 0, Theme.ACCENT_2)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        JLabel t = new JLabel(title);
        t.setForeground(Theme.TEXT_MUTED);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        value.setForeground(Theme.TEXT);
        value.setFont(new Font("SansSerif", Font.BOLD, 18));
        note.setForeground(Theme.TEXT_MUTED);
        note.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (javax.swing.JComponent c : new javax.swing.JComponent[] {t, value, note}) {
            c.setAlignmentX(0f);
            card.add(c);
        }
        if (bottom != null) {
            bottom.setAlignmentX(0f);
            card.add(Box.createVerticalStrut(4));
            card.add(bottom);
        }
        return card;
    }

    // ------------------------------------------------ smart insights setters
    public void showReminder(String text) {
        reminderLabel.setText(text);
        reminderPanel.setVisible(true);
    }

    public void hideReminder() {
        reminderPanel.setVisible(false);
    }

    public void setLitresPerPerson(double litres, int people, boolean aboveAverage) {
        lcdValue.setText(Double.isFinite(litres)?String.format("%.0f L", litres):"N/A");
        lcdValue.setForeground(aboveAverage ? Theme.DANGER_TEXT : Theme.SUCCESS);
        lcdNote.setText(String.format("%d people · Malaysia avg ≈ %.0f L", people,
                com.aquasense.util.SmartInsights.MALAYSIA_AVERAGE_LCD));
    }

    public void setTarget(double targetM3, double projectedM3) {
        if (targetM3 <= 0) {
            targetValue.setText("Not set");
            targetValue.setForeground(Theme.TEXT_MUTED);
            targetNote.setText("Set a monthly goal to get warned early");
            targetBar.setValue(0);
            return;
        }
        if(!Double.isFinite(projectedM3)){targetValue.setText("N/A"); targetNote.setText("Not enough usage data"); targetBar.setValue(0); targetValue.setForeground(Theme.TEXT_MUTED); return;}
        int percent = (int) Math.round(projectedM3 / targetM3 * 100);
        targetValue.setText(String.format("%.1f / %.0f m³", projectedM3, targetM3));
        boolean over = projectedM3 > targetM3;
        targetValue.setForeground(over ? Theme.DANGER_TEXT : Theme.SUCCESS);
        targetNote.setText(over ? String.format("Projected %d%% of target: over!", percent)
                                : String.format("Projected %d%% of target: on track", percent));
        targetBar.setValue(Math.min(percent, 100));
        targetBar.setForeground(over ? Theme.DANGER : Theme.ACCENT);
    }

    public void setLeakCheck(String value, String note, boolean warning) {
        leakValue.setText(value);
        leakValue.setForeground(warning ? Theme.DANGER_TEXT : Theme.SUCCESS);
        leakNote.setText(note);
    }

    public void setTips(java.util.List<String> tips) {
        StringBuilder sb = new StringBuilder("<html><b style='color:#22d3ee'>Tip:</b> ");
        sb.append(String.join("  &nbsp;•&nbsp; ", tips.subList(0, Math.min(2, tips.size()))));
        tipsLabel.setText(sb.append("</html>").toString());
    }

    public void addSetTargetListener(ActionListener l) { setTargetButton.addActionListener(l); }

    /** Asks the user for a monthly target; returns null if cancelled. */
    public String askTarget(double current) {
        return javax.swing.JOptionPane.showInputDialog(this,
                "Monthly water target in m³ (example: 25).\nType 0 to remove the target.",
                current > 0 ? String.valueOf(current) : "25");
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
        usageValue.setText(com.aquasense.util.UsageSummary.fmt(m3,"m³"));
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
        billValue.setText(com.aquasense.util.UsageSummary.money(rm));
    }

    /** Fills the month dropdown, e.g. "December 2026", without firing the listener. */
    public void setMonthOptions(java.util.List<String> months, String selected) {
        fillingMonths = true;
        monthCombo.removeAllItems();
        for (String m : months) {
            monthCombo.addItem(m);
        }
        monthCombo.setSelectedItem(selected);
        fillingMonths = false;
    }

    public String getSelectedMonth() {
        return (String) monthCombo.getSelectedItem();
    }

    public void setMonthHint(String text) {
        monthHint.setText(text);
    }

    public void addMonthListener(ActionListener l) {
        monthCombo.addActionListener(e -> {
            if (!fillingMonths) {
                l.actionPerformed(e);
            }
        });
    }

    /** For a finished month: the 3rd card shows the final bill instead of a projection. */
    public void setFinalMonth(double usageM3, double billRm) {
        projectedValue.setText(com.aquasense.util.UsageSummary.money(billRm));
        projectedBillLabel.setText("Estimate for "+com.aquasense.util.UsageSummary.fmt(usageM3,"m³"));
    }

    public void setProjection(double projectedM3, double projectedBillRm) {
        projectedValue.setText(com.aquasense.util.UsageSummary.fmt(projectedM3,"m³"));
        projectedBillLabel.setText("Est. bill "+com.aquasense.util.UsageSummary.money(projectedBillRm));
    }

    public void setComparison(double percentChange, double lastMonthM3) {
        String arrow = percentChange >= 0 ? "▲" : "▼";
        compareValue.setText(String.format("%s %.0f%%", arrow, Math.abs(percentChange)));
        compareValue.setForeground(percentChange > 0 ? Theme.DANGER : Theme.SUCCESS);
        lastMonthLabel.setText("Previous: "+com.aquasense.util.UsageSummary.fmt(lastMonthM3,"m³"));
    }

    /** Used when there is no reading this month yet, so a comparison is not possible. */
    public void setComparisonUnavailable(double lastMonthM3) {
        compareValue.setText("–");
        compareValue.setForeground(Theme.TEXT_MUTED);
        lastMonthLabel.setText("Previous: "+com.aquasense.util.UsageSummary.fmt(lastMonthM3,"m³"));
    }

    /** Shows the step-by-step guide for new users. */
    public void showHelp() {
        String td = "<td style='padding:4px 8px;border:1px solid #1e4063'>";
        String th = "<td style='padding:4px 8px;border:1px solid #1e4063;background:#0891b2;color:white'><b>";
        String guide = "<html><body style='font-family:SansSerif;font-size:12px;margin:10px;color:#e2e8f0'>"
            + "<h2 style='color:#22d3ee'>Welcome to AquaSense</h2>"
            + "AquaSense helps you track the water your home uses and shows your water bill "
            + "<b>before</b> it arrives, so you can save water and avoid a big bill.<br>"

            + "<h3 style='color:#22d3ee'>Getting started (first time)</h3>"
            + "<ol>"
            + "<li>Go outside and look at your <b>water meter</b>. Write down the black numbers "
            + "(this is how many m&sup3; your home has used since the meter was installed).</li>"
            + "<li>Click <b>Meter Readings</b>. Pick today's date (or click the calendar), type the "
            + "number, and click <b>Add Reading</b>.</li>"
            + "<li>Add another reading every few days or every week. AquaSense needs at least "
            + "<b>2 readings</b> to know how much water you used.</li>"
            + "<li>Come back to the <b>Dashboard</b> to see your usage and bill.</li>"
            + "</ol>"

            + "<h3 style='color:#22d3ee'>What the Dashboard shows</h3>"
            + "<ul>"
            + "<li><b>Usage</b> - water used this month = latest reading minus the reading at the "
            + "start of the month.<br><i>Example: 1300 - 1270 = 30 m&sup3;</i></li>"
            + "<li><b>Bill So Far</b> - the bill for the water used so far.</li>"
            + "<li><b>Projected End of Month</b> - how much you will use by the end of the month "
            + "if you keep using water at the same speed, and the estimated bill.</li>"
            + "<li><b>vs Last Month</b> - red &#9650; means you are using more than last month, "
            + "green &#9660; means less.</li>"
            + "<li><b>Show month</b> - choose an older month to see its available usage and estimated bill (full coverage required).</li>"
            + "</ul>"

            + "<h3 style='color:#22d3ee'>How your bill is calculated</h3>"
            + "Water is charged in <b>blocks</b>. The more you use, the higher the price for the "
            + "extra water (Melaka domestic tariff, SAMB, from 1 Aug 2025):<br><br>"
            + "<table style='border-collapse:collapse'>"
            + "<tr>" + th + "Water used</b></td>" + th + "Price per m&sup3;</b></td></tr>"
            + "<tr>" + td + "First 20 m&sup3;</td>" + td + "RM 0.94</td></tr>"
            + "<tr>" + td + "Next 15 m&sup3; (20 - 35)</td>" + td + "RM 1.69</td></tr>"
            + "<tr>" + td + "Above 35 m&sup3;</td>" + td + "RM 2.26</td></tr>"
            + "</table><br>"
            + "<b>Example for 30 m&sup3;:</b><br>"
            + "20 &times; RM 0.94 = RM 18.80<br>"
            + "10 &times; RM 1.69 = RM 16.90<br>"
            + "Total = <b>RM 35.70</b><br><br>"
            + "The <b>minimum charge</b> is RM 9.40 a month, so a monthly bill is never below that.<br>"
            + "Click <b>Bill Calculation</b> to see your own numbers step by step.<br>"

            + "<h3 style='color:#22d3ee'>How the projection works</h3>"
            + "Projected usage = usage so far &divide; days counted &times; days in the month<br>"
            + "<i>Example: 30 m&sup3; in 29 days &rarr; 30 &divide; 29 &times; 31 = 32.1 m&sup3;</i><br>"

            + "<h3 style='color:#22d3ee'>Alerts</h3>"
            + "If the projection is more than <b>30% higher</b> than last month, a red alert appears "
            + "on the Dashboard and is saved in <b>Alert History</b>.<br>"
            + "<i>Example: last month 23 m&sup3; &times; 1.3 = 29.9 m&sup3;. "
            + "A projection of 32.1 m&sup3; is higher, so you get an alert.</i><br>"
            + "When you see an alert: check for dripping taps, a running toilet, or a leaking pipe.<br>"

            + "<h3 style='color:#22d3ee'>Other pages</h3>"
            + "<ul>"
            + "<li><b>Usage Charts</b> - your usage month by month (line or bar chart).</li>"
            + "<li><b>PDF Report</b> - a monthly summary you can save as a PDF.</li>"
            + "<li><b>Profile</b> - change your name, household size and dated baseline; state is locked once readings exist. "
            + "Your state decides which water tariff is used.</li>"
            + "</ul>"

            + "<h3 style='color:#22d3ee'>Common problems</h3>"
            + "<ul>"
            + "<li><b>Typed a wrong reading?</b> Click it in Meter Readings, fix it, click Update "
            + "(or Delete).</li>"
            + "<li><b>Usage shows 0?</b> You need at least 2 readings.</li>"
            + "<li><b>\"Reading lower than previous\"?</b> A water meter only goes up. Check the number again.</li>"
            + "</ul>"
            + "</body></html>";

        javax.swing.JEditorPane pane = new javax.swing.JEditorPane("text/html", guide);
        pane.setEditable(false);
        pane.setCaretPosition(0);
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(pane);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "How to Use AquaSense", true);
        javax.swing.JButton close = new javax.swing.JButton("Got it");
        close.setBackground(PRIMARY);
        close.setForeground(Color.WHITE);
        close.addActionListener(e -> dialog.dispose());
        JPanel bottom = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        bottom.add(close);
        dialog.getContentPane().add(scroll, BorderLayout.CENTER);
        dialog.getContentPane().add(bottom, BorderLayout.SOUTH);
        dialog.setSize(640, 600);
        dialog.setLocationRelativeTo(this);
        javax.swing.SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
        dialog.setVisible(true);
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
