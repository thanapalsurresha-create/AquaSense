package com.aquasense.controller;

import com.aquasense.view.Theme;

import com.aquasense.dao.AlertDAO;
import com.aquasense.dao.ReadingDAO;
import com.aquasense.dao.TariffDAO;
import com.aquasense.dao.UserDAO;
import com.aquasense.model.Alert;
import com.aquasense.model.MeterReading;
import com.aquasense.model.TariffRate;
import com.aquasense.model.User;
import com.aquasense.util.BillCalculator;
import com.aquasense.util.DesktopNotifier;
import com.aquasense.util.SmartInsights;
import com.aquasense.util.TargetStore;
import com.aquasense.util.UsageAnalyzer;
import com.aquasense.view.AlertHistoryView;
import com.aquasense.view.BillBreakdownView;
import com.aquasense.view.DashboardView;
import com.aquasense.view.LoginView;
import com.aquasense.view.ProfileView;
import com.aquasense.view.ReadingView;
import com.aquasense.view.ReportView;
import com.aquasense.view.UsageChartView;
import java.awt.Color;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

/**
 * Controls the Dashboard: reads the user's meter readings and tariff rates from MySQL,
 * calculates usage, bill and projection (BillCalculator), and sends the numbers to DashboardView.
 */
public class DashboardController {
    private static final int DEMO_USER_ID = 2;          // "Demo Household" in aquasense.sql
    private static final int CHART_MONTHS = 6;
    private static final String DEFAULT_STATE = "Melaka";
    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);
    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter FULL_MONTH = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter SHORT_MONTH = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TODAY_LABEL = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH);

    private final DashboardView view;
    private final int userId;
    private String userName;

    // last values shown, used by the "Bill Calculation" window
    private List<TariffRate> lastRates = new ArrayList<>();
    private String lastState = DEFAULT_STATE;
    private UsageAnalyzer.MonthSoFar lastSoFar;
    private double lastProjected;
    private double lastMonthUsageShown;

    // used by the smart insights
    private int householdSize = 1;
    private List<MeterReading> readingsCache = new ArrayList<>();

    // month chosen in the "Show month" dropdown (default: this month)
    private YearMonth selectedMonth = YearMonth.now();

    private final UserDAO userDAO = new UserDAO();
    private final ReadingDAO readingDAO = new ReadingDAO();
    private final TariffDAO tariffDAO = new TariffDAO();
    private final AlertDAO alertDAO = new AlertDAO();

    /** Used after login: shows the dashboard for this user. */
    public DashboardController(DashboardView view, String userName, int userId) {
        this.view = view;
        this.userName = userName;
        this.userId = userId;
        addButtonActions();
        loadDashboard();
    }

    /** Used for testing without login: shows the demo household. */
    public DashboardController(DashboardView view, String userName) {
        this(view, userName, DEMO_USER_ID);
    }

    /** Fills the dashboard with real values from the database. */
    public void loadDashboard() {
        try {
            User user = userDAO.findById(userId);
            if (user != null) {
                userName = user.getFullName();
            }
            String state = (user != null && user.getState() != null) ? user.getState() : DEFAULT_STATE;
            double baseline = (user != null) ? user.getBaselineUsage() : 0;
            householdSize = (user != null && user.getHouseholdSize() > 0) ? user.getHouseholdSize() : 1;

            List<MeterReading> readings = readingDAO.getAllReadings(userId);
            List<TariffRate> rates = tariffDAO.getRatesByState(state);
            String billNote = state + " tiered rates";
            if (rates.isEmpty()) {
                // no tariff added for this state yet: use the default (Melaka) rates
                rates = tariffDAO.getRatesByState(DEFAULT_STATE);
                billNote = DEFAULT_STATE + " rates (default)";
            }
            // the state whose rates (and minimum charge) are really used
            lastState = billNote.startsWith(state) ? state : DEFAULT_STATE;

            readingsCache = readings;
            Map<YearMonth, Double> monthly = UsageAnalyzer.monthlyUsage(readings);
            fillMonthDropdown(monthly);
            view.setWelcomeName(userName);
            view.setTodayText("Today: " + LocalDate.now().format(TODAY_LABEL));
            if (!selectedMonth.equals(YearMonth.now())) {
                showFinishedMonth(selectedMonth, monthly, rates, billNote, baseline);
                lastRates = rates;
                lastState = billNote.startsWith(state) ? state : DEFAULT_STATE;
                showUsageChart(monthly, YearMonth.now(),
                        projectionFor(readings, YearMonth.now()));
                return;
            }
            view.setMonthHint("This month is not finished, so the 3rd card is a projection.");

            // 1. usage this month so far
            YearMonth thisMonth = YearMonth.now();
            UsageAnalyzer.MonthSoFar soFar = UsageAnalyzer.usageSoFar(readings, thisMonth);

            // 2. last month's usage (from readings, or the value given at registration)
            double lastMonthUsage = monthly.getOrDefault(thisMonth.minusMonths(1), baseline);

            // 3. bill so far, projection and projected bill (Piya's calculation rules)
            double billSoFar = BillCalculator.calculateBill(soFar.usage, rates);
            double projectedUsage = BillCalculator.projectMonthEnd(
                    soFar.usage, soFar.daysCounted, thisMonth.lengthOfMonth());
            double projectedBill = BillCalculator.calculateBill(projectedUsage, rates);
            if (projectedUsage > 0) {
                // a full monthly bill is never lower than the minimum charge
                projectedBill = BillCalculator.applyMinimumCharge(
                        projectedBill, BillCalculator.minimumChargeFor(lastState));
            }
            lastRates = rates;
            lastState = billNote.startsWith(state) ? state : DEFAULT_STATE;
            lastSoFar = soFar;
            lastProjected = projectedUsage;
            lastMonthUsageShown = lastMonthUsage;
            double percentChange = BillCalculator.percentChange(projectedUsage, lastMonthUsage);

            // 4. show the numbers
            String monthName = thisMonth.format(SHORT_MONTH);
            view.setCardTitles("Usage (" + monthName + ")",
                    "Bill So Far (" + monthName + ")",
                    "Projected End of " + monthName,
                    "vs Last Month (" + thisMonth.minusMonths(1).format(SHORT_MONTH) + ")");
            view.setUsageThisMonth(soFar.usage);
            boolean hasReadingThisMonth = soFar.latestReadingDate != null;
            if (readings.isEmpty()) {
                view.setUsageNote("add your first meter reading");
            } else if (!hasReadingThisMonth) {
                view.setUsageNote("no reading yet this month");
            } else {
                view.setUsageNote("from 1 to " + soFar.latestReadingDate.format(DAY_LABEL));
            }
            view.setBillSoFar(billSoFar);
            view.setBillNote(billNote);
            view.setProjection(projectedUsage, projectedBill);
            if (hasReadingThisMonth) {
                view.setComparison(percentChange, lastMonthUsage);
            } else {
                view.setComparisonUnavailable(lastMonthUsage);
            }

            // 5. high-usage alert (only when there is data for this month)
            boolean highUsage = hasReadingThisMonth && BillCalculator.isHighUsage(projectedUsage, lastMonthUsage);
            showSmartInsights(readings, soFar.usage, (int) soFar.daysCounted, projectedUsage, highUsage);
            if (highUsage) {
                DesktopNotifier.notify("alert-" + LocalDate.now(), "AquaSense: high water usage",
                        String.format("Projected %.1f m³ this month vs %.1f m³ last month. Check for leaks.",
                                projectedUsage, lastMonthUsage), true);
                view.showAlert(String.format("High usage alert: projected %.1f m³ this month is much higher "
                        + "than last month (%.1f m³).<br>Please check for leaks or wastage.",
                        projectedUsage, lastMonthUsage));
                saveAlertOncePerDay(projectedUsage, lastMonthUsage,
                        latestReadingText(readings, soFar.latestReadingDate));
            } else {
                view.hideAlert();
            }

            // 6. chart: last months + this month's projection
            showUsageChart(monthly, thisMonth, projectedUsage);

        } catch (SQLException ex) {
            view.setWelcomeName(userName);
            view.showError("Could not load your water data from the database.\n"
                    + "Please make sure MySQL (XAMPP) is running.\n\n" + ex.getMessage());
        }
    }

    /**
     * Saves the high-usage alert to the database (for Alert History),
     * but only once per day, so opening the dashboard again does not add duplicates.
     */
    /** e.g. "3 Dec 2026 (1274 m³)" - the reading the projection is based on. */
    private String latestReadingText(List<MeterReading> readings, LocalDate date) {
        for (MeterReading r : readings) {
            if (r.getReadingDate().equals(date)) {
                return String.format("%s (%.0f m³)", date.format(DAY_LABEL), r.getReadingValue());
            }
        }
        return date == null ? "-" : date.format(DAY_LABEL);
    }

    private void saveAlertOncePerDay(double projectedUsage, double lastMonthUsage, String readingText) {
        try {
            LocalDate today = LocalDate.now();
            for (Alert old : alertDAO.getAlertsByUser(userId)) {
                if (today.equals(old.getAlertDate())) {
                    return;   // already saved today
                }
            }
            String message = String.format("Projected %.1f m³ is much higher than last month (%.1f m³). "
                    + "Check for leaks or wastage. Based on your reading on %s.",
                    projectedUsage, lastMonthUsage, readingText);
            alertDAO.addAlert(new Alert(0, userId, today, projectedUsage, lastMonthUsage, message));
        } catch (SQLException ex) {
            // Database not available: the alert banner still shows, it just isn't saved.
            System.err.println("Could not save alert: " + ex.getMessage());
        }
    }

    /** Builds the monthly usage bar chart and puts it on the dashboard. */
    private void showUsageChart(Map<YearMonth, Double> monthly, YearMonth thisMonth, double projectedUsage) {
        // 1. The data: one bar per month (finished months from readings, this month = projection)
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        List<YearMonth> pastMonths = new ArrayList<>();
        for (YearMonth month : monthly.keySet()) {
            if (month.isBefore(thisMonth)) {
                pastMonths.add(month);
            }
        }
        int from = Math.max(0, pastMonths.size() - (CHART_MONTHS - 1));
        for (YearMonth month : pastMonths.subList(from, pastMonths.size())) {
            data.addValue(monthly.get(month), "Usage (m³)", month.format(MONTH_LABEL));
        }
        if (projectedUsage > 0 || !pastMonths.isEmpty()) {
            data.addValue(projectedUsage, "Usage (m³)", thisMonth.format(MONTH_LABEL) + "*");
        }

        // 2. Make the bar chart: title, x-axis label, y-axis label, data
        JFreeChart chart = ChartFactory.createBarChart(
                "Monthly Water Usage  (* = projected)", "Month", "Usage (m³)", data);

        // 3. Make it look nice: white background, AquaSense blue bars
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setNoDataMessage("No usage yet - add your meter readings to see the chart");
        Theme.styleChart(chart);
        plot.setNoDataMessagePaint(Theme.TEXT_MUTED);
        BarRenderer bars = (BarRenderer) plot.getRenderer();
        bars.setSeriesPaint(0, Theme.ACCENT);
        bars.setShadowVisible(false);
        bars.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());
        bars.setMaximumBarWidth(0.12);
        chart.removeLegend();

        // 4. Put the chart inside the box on the dashboard
        view.setChart(new ChartPanel(chart));
    }

    /** Connects the menu buttons to actions. */
    private void addButtonActions() {
        view.addDashboardListener(e -> {
            selectedMonth = YearMonth.now();
            loadDashboard();
        });

        // "Set target" -> monthly water goal
        view.addSetTargetListener(e -> askForTarget());

        // "Show month" dropdown -> reload the cards for that month
        view.addMonthListener(e -> {
            String chosen = view.getSelectedMonth();
            if (chosen != null) {
                selectedMonth = YearMonth.parse(chosen, FULL_MONTH);
                loadDashboard();
            }
        });

        // Meter Readings -> Mimi's screen (dashboard refreshes when it closes)
        view.addReadingsListener(e -> {
            ReadingView readingView = new ReadingView();
            new ReadingController(readingView, userId);
            refreshWhenClosed(readingView);
            readingView.setVisible(true);
        });

        // Usage Charts -> Wen's chart screen
        // Bill Calculation -> step-by-step breakdown of the bill
        view.addBreakdownListener(e -> showBillBreakdown());

        view.addChartsListener(e -> {
            UsageChartView chartView = new UsageChartView();
            new ChartController(chartView, userId);
            chartView.setVisible(true);
        });

        // Alert History -> list of saved high-usage alerts
        view.addAlertsListener(e -> {
            AlertHistoryView alertView = new AlertHistoryView();
            new AlertHistoryController(alertView, userId);
            alertView.setVisible(true);
        });

        // PDF Report -> Wen's report screen
        view.addReportListener(e -> {
            ReportView reportView = new ReportView();
            new ReportController(reportView, userId);
            reportView.setVisible(true);
        });

        // Profile -> edit name, household size, state (dashboard refreshes when it closes)
        view.addProfileListener(e -> {
            ProfileView profileView = new ProfileView();
            new ProfileController(profileView, userId);
            refreshWhenClosed(profileView);
            profileView.setVisible(true);
        });

        // How to Use -> step-by-step guide
        view.addHelpListener(e -> view.showHelp());

        // Logout -> back to the Login screen
        view.addLogoutListener(e -> {
            int choice = JOptionPane.showConfirmDialog(view, "Log out of AquaSense?",
                    "Logout", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                view.dispose();
                LoginView loginView = new LoginView();
                new UserController(loginView);
                loginView.setVisible(true);
            }
        });
    }

    /**
     * Smart features: litres per person per day, monthly target, leak check,
     * reading reminder, tips, and Windows notifications.
     */
    private void showSmartInsights(List<MeterReading> readings, double usage, int days,
                                   double projected, boolean highUsage) {
        // litres per person per day (like Air Selangor's LCD indicator)
        double lcd = SmartInsights.litresPerPersonPerDay(usage, householdSize, days);
        view.setLitresPerPerson(lcd, householdSize, lcd > SmartInsights.MALAYSIA_AVERAGE_LCD);

        // monthly target chosen by the user
        double target = TargetStore.getTarget(userId);
        view.setTarget(target, projected);
        if (target > 0 && projected > target && selectedMonth.equals(YearMonth.now())) {
            DesktopNotifier.notify("target-" + LocalDate.now(), "AquaSense: target warning",
                    String.format("You are heading for %.1f m³, above your %.0f m³ target.", projected, target),
                    true);
        }

        // leak check: sudden jump in daily use
        SmartInsights.LeakCheck leak = SmartInsights.leakCheck(readings);
        if (!leak.enoughData) {
            view.setLeakCheck("Need 3 readings", "Add more readings to check for leaks", false);
        } else if (leak.possibleLeak) {
            view.setLeakCheck("Possible leak!", String.format("%.2f m³/day now vs usual %.2f m³/day",
                    leak.latestPerDay, leak.usualPerDay), true);
            DesktopNotifier.notify("leak-" + LocalDate.now(), "AquaSense: possible leak",
                    "Your daily water use suddenly jumped. Check taps, toilet and pipes.", true);
        } else {
            view.setLeakCheck("No leak found", String.format("%.2f m³/day (usual %.2f)",
                    leak.latestPerDay, leak.usualPerDay), false);
        }

        // reminder to enter a reading
        long daysSince = SmartInsights.daysSinceLastReading(readings, LocalDate.now());
        if (SmartInsights.needsReminder(readings, LocalDate.now())) {
            String text = daysSince < 0
                    ? "Reminder: you have no meter readings yet. Click Meter Readings to add your first one."
                    : "Reminder: your last meter reading was " + daysSince
                      + " days ago. Add a new one so AquaSense can warn you in time.";
            view.showReminder(text);
            DesktopNotifier.notify("reminder-" + LocalDate.now(), "AquaSense reminder", text, false);
        } else {
            view.hideReminder();
        }

        view.setTips(SmartInsights.tips(highUsage, leak.possibleLeak, lcd));
    }

    /** "Set target" button: asks for a monthly goal in m³ and saves it. */
    private void askForTarget() {
        String text = view.askTarget(TargetStore.getTarget(userId));
        if (text == null) {
            return;
        }
        try {
            double value = Double.parseDouble(text.trim());
            if (value < 0 || value > 1000) {
                throw new NumberFormatException();
            }
            TargetStore.setTarget(userId, value);
            loadDashboard();
        } catch (NumberFormatException e) {
            view.showError("Target must be a number from 0 to 1000 (example: 25).");
        }
    }

    /** Month names in the dropdown: this month first, then every month that has usage. */
    private void fillMonthDropdown(Map<YearMonth, Double> monthly) {
        List<String> names = new ArrayList<>();
        names.add(YearMonth.now().format(FULL_MONTH));
        List<YearMonth> months = new ArrayList<>(monthly.keySet());
        java.util.Collections.sort(months, java.util.Collections.reverseOrder());
        for (YearMonth m : months) {
            if (!m.equals(YearMonth.now())) {
                names.add(m.format(FULL_MONTH));
            }
        }
        view.setMonthOptions(names, selectedMonth.format(FULL_MONTH));
    }

    /** Projected usage for a month (used for the chart's "*" bar). */
    private double projectionFor(List<MeterReading> readings, YearMonth month) {
        UsageAnalyzer.MonthSoFar s = UsageAnalyzer.usageSoFar(readings, month);
        return BillCalculator.projectMonthEnd(s.usage, s.daysCounted, month.lengthOfMonth());
    }

    /** Cards for a month that is already finished: real usage and the final bill. */
    private void showFinishedMonth(YearMonth month, Map<YearMonth, Double> monthly,
                                   List<TariffRate> rates, String billNote, double baseline) {
        double usage = monthly.getOrDefault(month, 0.0);
        double previous = monthly.getOrDefault(month.minusMonths(1), baseline);
        double tiered = BillCalculator.calculateBill(usage, rates);
        double finalBill = usage > 0
                ? BillCalculator.applyMinimumCharge(tiered, BillCalculator.minimumChargeFor(lastState)) : 0;
        String name = month.format(SHORT_MONTH);
        view.setCardTitles("Usage (" + name + ")", "Tiered Bill (" + name + ")",
                "Final Bill (" + name + ")",
                "vs " + month.minusMonths(1).format(SHORT_MONTH));
        view.setUsageThisMonth(usage);
        view.setUsageNote("whole month, 1 - " + month.atEndOfMonth().format(DAY_LABEL));
        view.setBillSoFar(tiered);
        view.setBillNote(billNote);
        view.setFinalMonth(usage, finalBill);
        if (previous > 0) {
            view.setComparison(BillCalculator.percentChange(usage, previous), previous);
        } else {
            view.setComparisonUnavailable(previous);
        }
        view.hideAlert();
        showSmartInsights(readingsCache, usage, month.lengthOfMonth(), usage, false);
        view.setMonthHint("Finished month: real usage and final bill.");
        // the Bill Calculation window shows this month too
        lastSoFar = new UsageAnalyzer.MonthSoFar(usage, month.lengthOfMonth(), month.atEndOfMonth());
        lastProjected = usage;
        lastMonthUsageShown = previous;
    }

    /** Opens the "How is my bill calculated?" window with this month's numbers. */
    private void showBillBreakdown() {
        if (lastSoFar == null) {
            view.showError("Your data is not loaded yet. Please click Dashboard first.");
            return;
        }
        YearMonth thisMonth = selectedMonth;
        BillBreakdownView breakdown = new BillBreakdownView(view);
        breakdown.setTitleText("Bill for " + thisMonth.format(FULL_MONTH) + "  (" + lastState + " tariff)");
        breakdown.setRows(BillCalculator.breakdown(lastSoFar.usage, lastRates));
        double billSoFar = BillCalculator.calculateBill(lastSoFar.usage, lastRates);
        breakdown.setTotalText(String.format("Water used so far: %.1f m³     Bill so far: RM %.2f",
                lastSoFar.usage, billSoFar));

        String upTo = lastSoFar.latestReadingDate == null ? "-" : lastSoFar.latestReadingDate.format(DAY_LABEL);
        double projectedBill = BillCalculator.calculateBill(lastProjected, lastRates);
        double finalBill = lastProjected > 0
                ? BillCalculator.applyMinimumCharge(projectedBill, BillCalculator.minimumChargeFor(lastState)) : 0;
        String html = "<html><body style='width:470px'>"
            + "<b>Step 1 - Water used:</b> new reading minus old reading, shared out by day so this month "
            + "only counts its own days "
            + String.format("= <b>%.1f m³</b> (readings up to %s).<br><br>", lastSoFar.usage, upTo)
            + "<b>Step 2 - Tiered bill:</b> each block is charged at its own rate (table above), "
            + "then the amounts are added up.<br><br>"
            + "<b>Step 3 - Projection:</b> usage so far ÷ days counted × days in month<br>"
            + String.format("= %.1f ÷ %d × %d = <b>%.1f m³</b> by month end.<br><br>",
                    lastSoFar.usage, lastSoFar.daysCounted, thisMonth.lengthOfMonth(), lastProjected)
            + String.format("<b>Step 4 - Estimated full bill:</b> tiered bill of %.1f m³ = RM %.2f. ",
                    lastProjected, projectedBill)
            + String.format("Minimum charge is RM %.2f, so the estimate is <b>RM %.2f</b>.<br><br>",
                    BillCalculator.minimumChargeFor(lastState), finalBill)
            + String.format("<b>Step 5 - Alert check:</b> an alert shows if the projection is more than "
                    + "30%% above last month (%.1f m³ × 1.3 = %.1f m³).",
                    lastMonthUsageShown, lastMonthUsageShown * BillCalculator.ALERT_THRESHOLD)
            + "<br><br><i>Tariff source: Syarikat Air Melaka Berhad (SAMB), domestic rates from 1 Aug 2025.</i>"
            + "</body></html>";
        breakdown.setStepsHtml(html);
        breakdown.setVisible(true);
    }

    /** Reloads the dashboard numbers after another window (readings, profile) is closed. */
    private void refreshWhenClosed(JFrame window) {
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                loadDashboard();
            }
        });
    }
}
