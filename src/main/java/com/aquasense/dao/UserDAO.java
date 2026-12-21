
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

        String sql = "SELECT * FROM users "
                + "WHERE email = ? AND password = ? "
                + "AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    // REGISTER
    public boolean register(User user)
            throws SQLException {

        String sql = "INSERT INTO users "
                + "(full_name, email, password, role, "
                + "household_size, state, baseline_usage, is_deleted) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 0)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setInt(5, user.getHouseholdSize());
            ps.setString(6, user.getState());
            ps.setDouble(7, user.getBaselineUsage());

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
                + "baseline_usage = ? "
                + "WHERE user_id = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setInt(3, user.getHouseholdSize());
            ps.setString(4, user.getState());
            ps.setDouble(5, user.getBaselineUsage());
            ps.setInt(6, user.getUserId());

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

        String sql = "UPDATE users SET is_deleted = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, active ? 0 : 1);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }

    // CONVERT DATABASE RECORD INTO USER OBJECT
    private User mapUser(ResultSet rs)
            throws SQLException {

        return new User(
                rs.getInt("user_id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getString("role"),
                rs.getInt("household_size"),
                rs.getString("state"),
                rs.getDouble("baseline_usage")
        );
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

