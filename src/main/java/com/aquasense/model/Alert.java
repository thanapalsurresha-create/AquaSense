package com.aquasense.model;

import java.time.LocalDate;

/** A high-usage alert raised by the system. Matches the "alerts" table. */
public class Alert {
    private int alertId;
    private int userId;
    private LocalDate alertDate;
    private double projectedUsage;
    private double lastMonthUsage;
    private String message;
    private java.time.YearMonth usageMonth;
    public java.time.YearMonth getUsageMonth(){return usageMonth;}
    public void setUsageMonth(java.time.YearMonth m){usageMonth=m;}

    public Alert() {
    }

    public Alert(int alertId, int userId, LocalDate alertDate, double projectedUsage,
                 double lastMonthUsage, String message) {
        this.alertId = alertId;
        this.userId = userId;
        this.alertDate = alertDate;
        this.projectedUsage = projectedUsage;
        this.lastMonthUsage = lastMonthUsage;
        this.message = message;
    }

    public int getAlertId() { return alertId; }
    public void setAlertId(int alertId) { this.alertId = alertId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public LocalDate getAlertDate() { return alertDate; }
    public void setAlertDate(LocalDate alertDate) { this.alertDate = alertDate; }

    public double getProjectedUsage() { return projectedUsage; }
    public void setProjectedUsage(double projectedUsage) { this.projectedUsage = projectedUsage; }

    public double getLastMonthUsage() { return lastMonthUsage; }
    public void setLastMonthUsage(double lastMonthUsage) { this.lastMonthUsage = lastMonthUsage; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}