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

    /** One active alert per user, persisted once per distinct calculation snapshot. */
    public boolean sync(int user, java.time.YearMonth month, String key, boolean high, double projected, double previous, String message) throws SQLException {
        try(Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement lock=c.prepareStatement("SELECT user_id FROM users WHERE user_id=? FOR UPDATE")) { lock.setInt(1,user); try(ResultSet rs=lock.executeQuery()){if(!rs.next()) throw new SQLException("User not found");} }
                try(PreparedStatement close=c.prepareStatement("UPDATE alerts SET status='CLOSED' WHERE user_id=? AND status='ACTIVE' AND usage_month<?")) {close.setInt(1,user);close.setDate(2,Date.valueOf(month.atDay(1)));close.executeUpdate();}
                try(PreparedStatement p=c.prepareStatement("UPDATE alerts SET status=? WHERE user_id=? AND status='ACTIVE' AND (source_key IS NULL OR source_key<>? OR ?=0)")) {
                    p.setString(1,high?"SUPERSEDED":(!Double.isFinite(projected)||!Double.isFinite(previous)||previous<=0?"UNASSESSED":"RESOLVED"));p.setInt(2,user);p.setString(3,key);p.setInt(4,high?1:0);p.executeUpdate();
                }
                boolean inserted=false;
                if(high) {
                    int existing=0;
                    try(PreparedStatement p=c.prepareStatement("SELECT alert_id FROM alerts WHERE user_id=? AND source_key=? AND is_deleted=0 LIMIT 1")) {
                        p.setInt(1,user);p.setString(2,key);
                        try(ResultSet rs=p.executeQuery()){if(rs.next()) existing=rs.getInt(1);}
                    }
                    if(existing>0) {
                        try(PreparedStatement p=c.prepareStatement("UPDATE alerts SET status='ACTIVE' WHERE alert_id=?")){p.setInt(1,existing);p.executeUpdate();}
                    } else {
                        try(PreparedStatement p=c.prepareStatement("INSERT INTO alerts(user_id,alert_date,projected_usage,last_month_usage,message,source_key,usage_month,status) VALUES(?,?,?,?,?,?,?,'ACTIVE')")) {
                            p.setInt(1,user);p.setDate(2,Date.valueOf(java.time.LocalDate.now()));p.setDouble(3,projected);p.setDouble(4,previous);p.setString(5,message);p.setString(6,key);p.setDate(7,Date.valueOf(month.atDay(1)));p.executeUpdate(); inserted=true;
                        }
                    }
                }
                c.commit();return inserted;
            } catch(SQLException ex){c.rollback();throw ex;}
        }
    }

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

        Alert alert=new Alert(
                rs.getInt("alert_id"),
                rs.getInt("user_id"),
                rs.getDate("alert_date").toLocalDate(),
                rs.getDouble("projected_usage"),
                rs.getDouble("last_month_usage"),
                "["+rs.getString("status")+"] "+rs.getString("message")
        );
        Date month=rs.getDate("usage_month");
        if(month!=null) alert.setUsageMonth(java.time.YearMonth.from(month.toLocalDate()));
        return alert;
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
