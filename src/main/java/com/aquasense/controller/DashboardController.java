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

    private com.aquasense.util.UsageSummary summary;
    public void loadDashboard() {
        try {
            User user=userDAO.findById(userId);
            if(user==null) throw new SQLException("User not found");
            userName=user.getFullName(); householdSize=Math.max(1,user.getHouseholdSize());
            readingsCache=readingDAO.getAllReadings(userId);
            List<YearMonth> months=com.aquasense.util.HistoryPeriods.months(readingsCache,user.getBaselineMonth(),YearMonth.now());
            if(!months.contains(selectedMonth)) selectedMonth=YearMonth.now();
            fillMonthDropdown(months);
            view.setWelcomeName(userName);
            view.setTodayText("Today: "+LocalDate.now().format(TODAY_LABEL));
            summary=new com.aquasense.util.UsageSummary(readingsCache,user,selectedMonth,tariffDAO.getSchedule(user.getState(),selectedMonth));
            com.aquasense.util.UsageSummary x=summary;
            String name=selectedMonth.format(SHORT_MONTH);
            view.setCardTitles("Recorded usage ("+name+")","Tiered charge on covered usage",
                x.current?"Projected end of "+name:"Estimated monthly bill",
                "vs "+selectedMonth.minusMonths(1).format(SHORT_MONTH));
            view.setUsageThisMonth(x.period.usage);
            view.setUsageNote(x.period.daysCounted+" / "+selectedMonth.lengthOfMonth()+" days covered");
            if(!x.period.available()) view.setUsageNote("Need two dated readings");
            view.setBillSoFar(x.tiered);
            view.setBillNote(x.billNote());
            if(x.current) view.setProjection(x.fullUsage,x.fullBill);
            else view.setFinalMonth(x.fullUsage,x.fullBill);
            if(Double.isFinite(x.change)) view.setComparison(x.change,x.previous);
            else view.setComparisonUnavailable(x.previous);
            view.setMonthHint(x.current ? (x.period.available() ? "Projection uses covered days. Open Bill Calculation for the formula." : "Add a dated meter reading; two readings are needed for usage.") : "Historical estimates: full bill requires full-month coverage.");
            com.aquasense.util.UsageSummary now = x.current ? x : new com.aquasense.util.UsageSummary(readingsCache,user,YearMonth.now(),null);
            boolean high=BillCalculator.isHighUsage(now.fullUsage,now.previous);
            String key=String.format(Locale.ROOT,"%s|%.8f|%.8f|%s|%d",now.month,now.fullUsage,now.previous,now.period.latestReadingDate,now.period.daysCounted);
            key=java.util.UUID.nameUUIDFromBytes(key.getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
            String message=String.format(Locale.US,"Projected %.2f m3 vs %.2f m3 last month. Check usage. Coverage ends %s.",now.fullUsage,now.previous,now.period.latestReadingDate);
            boolean fresh=false;
            try { fresh=alertDAO.sync(userId,now.month,key,high,now.fullUsage,now.previous,message); }
            catch(SQLException ex) { view.showError("Usage calculated, but alert history could not be saved: "+ex.getMessage()); }
            if(x.current) {
                showSmartInsights(readingsCache,x.period.usage,(int)x.period.daysCounted,x.fullUsage,high);
                if(high) {
                    view.showAlert(message);
                    if(fresh) DesktopNotifier.notify("alert-"+userId+"-"+key,"AquaSense: high usage",message,true);
                } else view.hideAlert();
            } else {
                view.hideAlert(); view.hideReminder(); view.setLitresPerPerson(Double.NaN,householdSize,false);
                view.setTarget(TargetStore.getTarget(userId),Double.NaN);
                view.setLeakCheck("Current month only","Select current month for leak check",false);
                view.setTips(java.util.Collections.singletonList("Historical usage is estimated when reading intervals span months."));
            }
            showUsageChart(selectedMonth,x.current,x.fullUsage);
        } catch(SQLException ex) {
            summary=null;
            view.setUsageThisMonth(Double.NaN); view.setBillSoFar(Double.NaN); view.setProjection(Double.NaN,Double.NaN);
            view.setComparisonUnavailable(Double.NaN); view.hideAlert();
            view.showError("Could not load dashboard: "+ex.getMessage());
        }
    }

    /** Builds the monthly usage bar chart and puts it on the dashboard. */
    private void showUsageChart(YearMonth thisMonth, boolean current, double projectedUsage) {
        // 1. The data: one bar per month (finished months from readings, this month = projection)
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        for(int i=CHART_MONTHS-1;i>=0;i--) {
            YearMonth m=thisMonth.minusMonths(i);
            UsageAnalyzer.MonthSoFar period=UsageAnalyzer.usageSoFar(readingsCache,m);
            Double value= i==0 && current ? (Double.isFinite(projectedUsage)?projectedUsage:null) : (period.available()?period.usage:null);
            String label=m.format(SHORT_MONTH)+(i==0 && current?"*":period.available() && (!period.complete(m)||period.apportioned)?"†":"");
            data.addValue((Number)value,"Usage (m³)",label);
        }

        // 2. Make the bar chart: title, x-axis label, y-axis label, data
        JFreeChart chart = ChartFactory.createBarChart(
                "Monthly Usage (* projected; † partial/estimated)", "Month", "Usage (m³)", data);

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
            refreshWhenClosed(chartView);
            chartView.setVisible(true);
        });

        // Alert History -> list of saved high-usage alerts
        view.addAlertsListener(e -> {
            AlertHistoryView alertView = new AlertHistoryView();
            new AlertHistoryController(alertView, userId);
            refreshWhenClosed(alertView);
            alertView.setVisible(true);
        });

        // PDF Report -> Wen's report screen
        view.addReportListener(e -> {
            ReportView reportView = new ReportView();
            new ReportController(reportView, userId);
            refreshWhenClosed(reportView);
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
            DesktopNotifier.notify("target-" + userId + "-" + LocalDate.now(), "AquaSense: target warning",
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
            DesktopNotifier.notify("leak-" + userId + "-" + LocalDate.now(), "AquaSense: possible leak",
                    "Your daily water use suddenly jumped. Check taps, toilet and pipes.", true);
        } else {
            view.setLeakCheck("No spike detected", String.format("%.2f m³/day (usual %.2f)",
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
            DesktopNotifier.notify("reminder-" + userId + "-" + LocalDate.now(), "AquaSense reminder", text, false);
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
            if (!Double.isFinite(value) || value < 0 || value > 1000) {
                throw new NumberFormatException();
            }
            TargetStore.setTarget(userId, value);
            loadDashboard();
        } catch (NumberFormatException e) {
            view.showError("Target must be a number from 0 to 1000 (example: 25).");
        }
    }

    /** Month names in the dropdown: this month first, then every month that has usage. */
    private void fillMonthDropdown(List<YearMonth> months) {
        List<String> names=new ArrayList<>();
        for(YearMonth m:months) names.add(m.format(FULL_MONTH));
        view.setMonthOptions(names,selectedMonth.format(FULL_MONTH));
    }

    private void showBillBreakdown() {
        if(summary==null) { view.showError("Dashboard data is unavailable."); return; }
        com.aquasense.util.UsageSummary x=summary;
        BillBreakdownView b=new BillBreakdownView(view);
        b.setTitleText((x.current?"Projected monthly bill: ":"Estimated monthly bill: ")+x.month.format(FULL_MONTH));
        if(x.schedule!=null && Double.isFinite(x.fullUsage))
            b.setRows(BillCalculator.breakdown(x.fullUsage,x.schedule.rates));
        b.setTotalText("Estimated full-month bill (incl. minimum): "+com.aquasense.util.UsageSummary.money(x.fullBill));
        b.setStepsHtml("<html><body style='width:560px'><b>1. Measured consumption:</b> subtract consecutive cumulative meter readings. Allocate intervals spanning months by average daily use.<br><br><b>2. Coverage:</b> "+x.period.description(x.month)
            +"<br>Measured/allocated usage: "+com.aquasense.util.UsageSummary.fmt(x.period.usage,"m³")
            +"<br><br><b>3. Monthly usage:</b> "+x.projectionExplanation()
            +"<br><br><b>4. Monthly bill:</b> the table applies the published tariff to the full-month estimate; "+x.billNote()+"."
            +"<br><br><b>5. Comparison:</b> "+x.comparisonExplanation()+"<br><br>High usage: more than 30% above the previous comparable month (project rule). Estimate only, not an official invoice.</body></html>");
        b.setVisible(true);
    }
    private void refreshWhenClosed(JFrame window) {
        view.setVisible(false);
        window.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                if(view.isDisplayable()){ view.setVisible(true); loadDashboard(); }
            }
        });
    }
}
