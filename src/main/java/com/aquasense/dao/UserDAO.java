
package com.aquasense.dao;

import com.aquasense.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // LOGIN
    public User login(String email, String password)
            throws SQLException {

        String sql = "SELECT * FROM users WHERE email=? AND is_deleted=0";
        try(Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement(sql)){
            ps.setString(1,email);
            User user;
            try(ResultSet rs=ps.executeQuery()){
                if(!rs.next())return null;
                user=mapUser(rs);
            }
            String stored=user.getPassword();
            if(!com.aquasense.util.PasswordHash.matches(password,stored))return null;
            if(!com.aquasense.util.PasswordHash.isHashed(stored)){
                String hash=com.aquasense.util.PasswordHash.hash(password);
                try(PreparedStatement upgrade=conn.prepareStatement("UPDATE users SET password=? WHERE user_id=? AND BINARY password=? AND is_deleted=0")){
                    upgrade.setString(1,hash);upgrade.setInt(2,user.getUserId());upgrade.setString(3,stored);
                    if(upgrade.executeUpdate()!=1)return null;
                }
                user.setPassword(hash);
            }
            return user;
        }
    }

    // REGISTER
    public boolean register(User user)
            throws SQLException {

        String sql = "INSERT INTO users "
                + "(full_name, email, password, role, "
                + "household_size, state, baseline_usage, baseline_month, is_deleted) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, com.aquasense.util.PasswordHash.hash(user.getPassword()));
            ps.setString(4, user.getRole());
            ps.setInt(5, user.getHouseholdSize());
            ps.setString(6, user.getState());
            ps.setDouble(7, user.getBaselineUsage());
            ps.setDate(8, user.getBaselineMonth()==null?null:java.sql.Date.valueOf(user.getBaselineMonth().atDay(1)));

            int result = ps.executeUpdate();

            if (result > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setUserId(rs.getInt(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    // UPDATE PROFILE
    public boolean updateProfile(User user)
            throws SQLException {

        String sql = "UPDATE users SET "
                + "full_name = ?, email = ?, "
                + "household_size = ?, state = ?, "
                + "baseline_usage = ?, baseline_month = ? "
                + "WHERE user_id = ? AND is_deleted = 0 AND (state <=> ? OR NOT EXISTS (SELECT 1 FROM meter_readings WHERE meter_readings.user_id=users.user_id))";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setInt(3, user.getHouseholdSize());
            ps.setString(4, user.getState());
            ps.setDouble(5, user.getBaselineUsage());
            ps.setDate(6, user.getBaselineMonth()==null?null:java.sql.Date.valueOf(user.getBaselineMonth().atDay(1)));
            ps.setInt(7, user.getUserId());
            ps.setString(8,user.getState());

            return ps.executeUpdate() > 0;
        }
    }

    // GET ALL ACTIVE USERS (ADMIN)
    public List<User> getAllUsers()
            throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = "SELECT * FROM users "
                + "WHERE is_deleted = 0 "
                + "ORDER BY user_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }
        }

        return users;
    }

    // FIND ONE USER BY ID (active or not)
    public User findById(int userId)
            throws SQLException {

        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    // CHECK IF AN EMAIL IS ALREADY REGISTERED
    public boolean emailExists(String email)
            throws SQLException {

        String sql = "SELECT user_id FROM users WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // GET USERS BY STATUS (ADMIN): active = is_deleted 0, inactive = is_deleted 1
    public List<User> getUsersByStatus(boolean active)
            throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = "SELECT * FROM users "
                + "WHERE is_deleted = ? "
                + "ORDER BY user_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, active ? 0 : 1);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }
        }

        return users;
    }

    // ACTIVATE OR DEACTIVATE A USER (ADMIN) - soft delete, row is kept
    public boolean setActive(int userId, boolean active)
            throws SQLException {

        String sql = "UPDATE users SET is_deleted = ? WHERE user_id = ? AND (role <> 'ADMIN' OR ? = 1)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, active ? 0 : 1);
            ps.setInt(2, userId);
            ps.setInt(3,active?1:0);

            return ps.executeUpdate() > 0;
        }
    }

    // CONVERT DATABASE RECORD INTO USER OBJECT
    private User mapUser(ResultSet rs)
            throws SQLException {

        User user = new User(
                rs.getInt("user_id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getString("role"),
                rs.getInt("household_size"),
                rs.getString("state"),
                rs.getDouble("baseline_usage")
        );
        java.sql.Date month=rs.getDate("baseline_month");
        if(month!=null) user.setBaselineMonth(java.time.YearMonth.from(month.toLocalDate()));
        return user;
    }

    // TEST USER DAO
    public static void main(String[] args) {

        UserDAO dao = new UserDAO();

        try {
            User user = dao.login(
                    "user@aquasense.com",
                    "user123"
            );

            if (user != null) {
                System.out.println("Login successful!");
                System.out.println("Name: " + user.getFullName());
                System.out.println("Email: " + user.getEmail());
            } else {
                System.out.println("Invalid email or password.");
            }

            System.out.println("\nAll Active Users:");

            List<User> users = dao.getAllUsers();

            for (User u : users) {
                System.out.println(
                        u.getUserId() + " - "
                        + u.getFullName() + " - "
                        + u.getRole()
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

