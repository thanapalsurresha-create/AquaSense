package com.aquasense.dao;

import com.aquasense.model.MeterReading;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

import java.util.ArrayList;
import java.util.List;

public class ReadingDAO {

    // ADD METER READING
    public boolean addReading(MeterReading reading)
            throws SQLException {

        String sql = "INSERT INTO meter_readings "
                + "(user_id, reading_date, reading_value, "
                + "note, is_deleted) VALUES (?, ?, ?, ?, 0)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, reading.getUserId());
            ps.setDate(2, Date.valueOf(reading.getReadingDate()));
            ps.setDouble(3, reading.getReadingValue());
            ps.setString(4, reading.getNote());

            return ps.executeUpdate() > 0;
        }
    }

    // VIEW ALL ACTIVE METER READINGS
    public List<MeterReading> getAllReadings(int userId)
            throws SQLException {

        List<MeterReading> readings = new ArrayList<>();

        String sql = "SELECT * FROM meter_readings "
                + "WHERE user_id = ? AND is_deleted = 0 "
                + "ORDER BY reading_date ASC, reading_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    readings.add(mapReading(rs));
                }
            }
        }

        return readings;
    }

    // SEARCH METER READING BY DATE
    public List<MeterReading> searchReadings(
            int userId, String keyword) throws SQLException {

        List<MeterReading> readings = new ArrayList<>();

        String sql = "SELECT * FROM meter_readings "
                + "WHERE user_id = ? AND is_deleted = 0 "
                + "AND CAST(reading_date AS CHAR) LIKE ? "
                + "ORDER BY reading_date ASC, reading_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    readings.add(mapReading(rs));
                }
            }
        }

        return readings;
    }

    // UPDATE METER READING
    public boolean updateReading(MeterReading reading)
            throws SQLException {

        String sql = "UPDATE meter_readings SET "
                + "reading_date = ?, reading_value = ?, note = ? "
                + "WHERE reading_id = ? AND user_id = ? "
                + "AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(reading.getReadingDate()));
            ps.setDouble(2, reading.getReadingValue());
            ps.setString(3, reading.getNote());
            ps.setInt(4, reading.getReadingId());
            ps.setInt(5, reading.getUserId());

            return ps.executeUpdate() > 0;
        }
    }

    // SOFT DELETE METER READING
    public boolean deleteReading(int readingId, int userId)
            throws SQLException {

        String sql = "UPDATE meter_readings SET is_deleted = 1 "
                + "WHERE reading_id = ? AND user_id = ? "
                + "AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, readingId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }

    // FIND METER READING BY ID
    public MeterReading findReading(int readingId, int userId)
            throws SQLException {

        String sql = "SELECT * FROM meter_readings "
                + "WHERE reading_id = ? AND user_id = ? "
                + "AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, readingId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapReading(rs);
                }
            }
        }

        return null;
    }

    // CONVERT DATABASE RECORD INTO OBJECT
    private MeterReading mapReading(ResultSet rs)
            throws SQLException {

        return new MeterReading(
                rs.getInt("reading_id"),
                rs.getInt("user_id"),
                rs.getDate("reading_date").toLocalDate(),
                rs.getDouble("reading_value"),
                rs.getString("note")
        );
    }
}