package com.aquasense.dao;

import com.aquasense.model.Alert;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

import java.util.ArrayList;
import java.util.List;

public class AlertDAO {

    // ADD ALERT
    public boolean addAlert(Alert alert)
            throws SQLException {

        String sql = "INSERT INTO alerts "
                + "(user_id, alert_date, projected_usage, "
                + "last_month_usage, message, is_deleted) "
                + "VALUES (?, ?, ?, ?, ?, 0)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, alert.getUserId());
            ps.setDate(2, Date.valueOf(alert.getAlertDate()));
            ps.setDouble(3, alert.getProjectedUsage());
            ps.setDouble(4, alert.getLastMonthUsage());
            ps.setString(5, alert.getMessage());

            return ps.executeUpdate() > 0;
        }
    }

    // GET ALERTS BY USER
    public List<Alert> getAlertsByUser(int userId)
            throws SQLException {

        List<Alert> alerts = new ArrayList<>();

        String sql = "SELECT * FROM alerts "
                + "WHERE user_id = ? AND is_deleted = 0 "
                + "ORDER BY alert_date DESC, alert_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    alerts.add(mapAlert(rs));
                }
            }
        }

        return alerts;
    }

    // CONVERT DATABASE RECORD INTO ALERT OBJECT
    private Alert mapAlert(ResultSet rs)
            throws SQLException {

        return new Alert(
                rs.getInt("alert_id"),
                rs.getInt("user_id"),
                rs.getDate("alert_date").toLocalDate(),
                rs.getDouble("projected_usage"),
                rs.getDouble("last_month_usage"),
                rs.getString("message")
        );
    }

    // TEST ALERT DAO
    public static void main(String[] args) {

        AlertDAO dao = new AlertDAO();

        try {
            List<Alert> alerts = dao.getAlertsByUser(2);

            System.out.println("Alert History:");

            if (alerts.isEmpty()) {
                System.out.println("No alerts found.");
            }

            for (Alert alert : alerts) {

                System.out.println(
                        "Alert ID: " + alert.getAlertId()
                );

                System.out.println(
                        "Date: " + alert.getAlertDate()
                );

                System.out.println(
                        "Projected Usage: "
                        + alert.getProjectedUsage()
                );

                System.out.println(
                        "Last Month Usage: "
                        + alert.getLastMonthUsage()
                );

                System.out.println(
                        "Message: " + alert.getMessage()
                );

                System.out.println("--------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
