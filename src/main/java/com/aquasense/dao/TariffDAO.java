
package com.aquasense.dao;

import com.aquasense.model.TariffRate;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import java.util.ArrayList;
import java.util.List;

public class TariffDAO {

    // GET TARIFF RATES BY STATE
    public List<TariffRate> getRatesByState(String state)
            throws SQLException {

        List<TariffRate> rates = new ArrayList<>();

        String sql = "SELECT * FROM tariff_rates "
                + "WHERE state = ? AND is_deleted = 0 "
                + "ORDER BY min_usage ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, state);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    rates.add(mapTariffRate(rs));
                }
            }
        }

        return rates;
    }

    // GET ALL ACTIVE TARIFF RATES (ADMIN)
    public List<TariffRate> getAllRates()
            throws SQLException {

        List<TariffRate> rates = new ArrayList<>();

        String sql = "SELECT * FROM tariff_rates "
                + "WHERE is_deleted = 0 "
                + "ORDER BY state ASC, min_usage ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rates.add(mapTariffRate(rs));
            }
        }

        return rates;
    }

    // ADD TARIFF RATE
    public boolean addRate(TariffRate rate)
            throws SQLException {

        String sql = "INSERT INTO tariff_rates "
                + "(state, min_usage, max_usage, rate_per_m3, is_deleted) "
                + "VALUES (?, ?, ?, ?, 0)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rate.getState());
            ps.setDouble(2, rate.getMinUsage());

            if (rate.getMaxUsage() == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setDouble(3, rate.getMaxUsage());
            }

            ps.setDouble(4, rate.getRatePerM3());

            return ps.executeUpdate() > 0;
        }
    }

    // UPDATE TARIFF RATE
    public boolean updateRate(TariffRate rate)
            throws SQLException {

        String sql = "UPDATE tariff_rates SET "
                + "state = ?, min_usage = ?, "
                + "max_usage = ?, rate_per_m3 = ? "
                + "WHERE tariff_id = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rate.getState());
            ps.setDouble(2, rate.getMinUsage());

            if (rate.getMaxUsage() == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setDouble(3, rate.getMaxUsage());
            }

            ps.setDouble(4, rate.getRatePerM3());
            ps.setInt(5, rate.getTariffId());

            return ps.executeUpdate() > 0;
        }
    }

    // SOFT DELETE TARIFF RATE
    public boolean softDelete(int tariffId)
            throws SQLException {

        String sql = "UPDATE tariff_rates SET is_deleted = 1 "
                + "WHERE tariff_id = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, tariffId);

            return ps.executeUpdate() > 0;
        }
    }

    // CONVERT DATABASE RECORD INTO TARIFF RATE OBJECT
    private TariffRate mapTariffRate(ResultSet rs)
            throws SQLException {

        double maxUsage = rs.getDouble("max_usage");

        Double max = rs.wasNull() ? null : maxUsage;

        return new TariffRate(
                rs.getInt("tariff_id"),
                rs.getString("state"),
                rs.getDouble("min_usage"),
                max,
                rs.getDouble("rate_per_m3")
        );
    }

    // TEST TARIFF DAO
    public static void main(String[] args) {

        TariffDAO dao = new TariffDAO();

        try {
            List<TariffRate> rates =
                    dao.getRatesByState("Melaka");

            System.out.println("Tariff Rates for Melaka:");

            for (TariffRate rate : rates) {

                System.out.println(
                        "Tariff ID: " + rate.getTariffId()
                );

                System.out.println(
                        "Minimum Usage: " + rate.getMinUsage()
                );

                System.out.println(
                        "Maximum Usage: " + rate.getMaxUsage()
                );

                System.out.println(
                        "Rate per m3: RM " + rate.getRatePerM3()
                );

                System.out.println("--------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

