package com.aquasense.model;

/** Represents a user of AquaSense (household or admin). Matches the "users" table. */
public class User {
    private int userId;
    private String fullName;
    private String email;
    private String password;
    private String role;            // "HOUSEHOLD" or "ADMIN"
    private int householdSize;
    private String state;
    private double baselineUsage;   // last month's usage (m3) entered at registration

    private java.time.YearMonth baselineMonth;
    public java.time.YearMonth getBaselineMonth() { return baselineMonth; }
    public void setBaselineMonth(java.time.YearMonth month) { baselineMonth=month; }

    public User() {
    }

    public User(int userId, String fullName, String email, String password, String role,
                int householdSize, String state, double baselineUsage) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.householdSize = householdSize;
        this.state = state;
        this.baselineUsage = baselineUsage;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public int getHouseholdSize() { return householdSize; }
    public void setHouseholdSize(int householdSize) { this.householdSize = householdSize; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public double getBaselineUsage() { return baselineUsage; }
    public void setBaselineUsage(double baselineUsage) { this.baselineUsage = baselineUsage; }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}