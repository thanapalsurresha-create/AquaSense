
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

    public com.aquasense.model.TariffSchedule getSchedule(String state, java.time.YearMonth month) throws SQLException {
        try (Connection c=DBConnection.getConnection();
             PreparedStatement p=c.prepareStatement("SELECT * FROM tariff_schedules WHERE state=? AND effective_month<=? ORDER BY effective_month DESC LIMIT 1")) {
            p.setString(1,state); p.setDate(2,java.sql.Date.valueOf(month.atDay(1)));
            try(ResultSet rs=p.executeQuery()) {
                if(!rs.next()) return null;
                int id=rs.getInt("schedule_id");
                java.time.YearMonth effective=java.time.YearMonth.from(rs.getDate("effective_month").toLocalDate());
                double minimum=rs.getDouble("minimum_charge");
                List<TariffRate> blocks=new ArrayList<>();
                try(PreparedStatement q=c.prepareStatement("SELECT * FROM tariff_schedule_blocks WHERE schedule_id=? ORDER BY min_usage")) {
                    q.setInt(1,id);
                    try(ResultSet b=q.executeQuery()) {
                        while(b.next()) {
                            double max=b.getDouble("max_usage");
                            Double upper=b.wasNull()?null:max;
                            blocks.add(new TariffRate(b.getInt("block_id"),state,b.getDouble("min_usage"),upper,b.getDouble("rate_per_m3")));
                        }
                    }
                }
                return com.aquasense.util.BillCalculator.isCompleteTariff(blocks)
                    ? new com.aquasense.model.TariffSchedule(effective,minimum,blocks) : null;
            }
        }
    }
    public void publish(String state, java.time.YearMonth month, double minimum) throws SQLException {
        if(month.isBefore(java.time.YearMonth.now())) throw new SQLException("Cannot publish a tariff retroactively.");
        if(!Double.isFinite(minimum) || minimum<0 || minimum>99999999.99) throw new SQLException("Invalid minimum charge.");
        if(getSchedule(state,java.time.YearMonth.now())!=null && !month.isAfter(java.time.YearMonth.now()))
            throw new SQLException("An active tariff exists. Publish changes from next month or later.");
        saveSchedule(state,month,minimum,getRatesByState(state));
    }
    private void saveSchedule(String state, java.time.YearMonth month, double minimum, List<TariffRate> blocks) throws SQLException {
        if(!com.aquasense.util.BillCalculator.isCompleteTariff(blocks)) throw new SQLException("Tariff must cover 0 to unlimited, without gaps or overlaps.");
        try(Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try(PreparedStatement p=c.prepareStatement("INSERT INTO tariff_schedules(state,effective_month,minimum_charge) VALUES(?,?,?)",java.sql.Statement.RETURN_GENERATED_KEYS)) {
                p.setString(1,state); p.setDate(2,java.sql.Date.valueOf(month.atDay(1))); p.setDouble(3,minimum); p.executeUpdate();
                int id;
                try(ResultSet rs=p.getGeneratedKeys()) { if(!rs.next()) throw new SQLException("Schedule ID unavailable."); id=rs.getInt(1); }
                try(PreparedStatement q=c.prepareStatement("INSERT INTO tariff_schedule_blocks(schedule_id,min_usage,max_usage,rate_per_m3) VALUES(?,?,?,?)")) {
                    for(TariffRate r:blocks) {
                        q.setInt(1,id); q.setDouble(2,r.getMinUsage());
                        if(r.getMaxUsage()==null) q.setNull(3,Types.DECIMAL); else q.setDouble(3,r.getMaxUsage());
                        q.setDouble(4,r.getRatePerM3()); q.addBatch();
                    }
                    q.executeBatch();
                }
                c.commit();
            } catch(SQLException ex) { c.rollback(); throw ex; }
        }
    }
    /** Only migrate the known tariff supplied in the original project, never guess other states. */
    public void seedOriginalMelaka() throws SQLException {
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT 1 FROM tariff_schedules WHERE state='Melaka' LIMIT 1"); ResultSet rs=p.executeQuery()) {
            if(rs.next()) return;
        }
        List<TariffRate> r=getRatesByState("Melaka");
        if(r.size()==3 && com.aquasense.util.BillCalculator.isCompleteTariff(r)
            && r.get(0).getMaxUsage()==20 && r.get(1).getMaxUsage()==35
            && r.get(0).getRatePerM3()==.94 && r.get(1).getRatePerM3()==1.69 && r.get(2).getRatePerM3()==2.26)
            saveSchedule("Melaka",java.time.YearMonth.of(2025,8),9.40,r);
    }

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

