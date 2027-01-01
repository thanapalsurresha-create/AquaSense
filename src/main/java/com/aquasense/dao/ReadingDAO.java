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

    public boolean hasHistory(int userId) throws SQLException {
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT 1 FROM meter_readings WHERE user_id=? LIMIT 1")) {
            p.setInt(1,userId);try(ResultSet r=p.executeQuery()){return r.next();}
        }
    }
    public boolean addReading(MeterReading reading) throws SQLException {
        return change(reading,reading.getUserId(),-1,"ADD","New measured reading");
    }
    public boolean updateReading(MeterReading reading,String reason) throws SQLException {
        return change(reading,reading.getUserId(),reading.getReadingId(),"UPDATE",reason);
    }
    public boolean deleteReading(int id,int userId,String reason) throws SQLException {
        return change(null,userId,id,"DELETE",reason);
    }
    private boolean change(MeterReading reading,int user,int id,String action,String reason) throws SQLException {
        if(reason==null || reason.trim().isEmpty() || reason.length()>255) throw new SQLException("A correction reason (1-255 characters) is required.");
        try(Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement p=c.prepareStatement("SELECT user_id FROM users WHERE user_id=? AND is_deleted=0 FOR UPDATE")) {
                    p.setInt(1,user);try(ResultSet rs=p.executeQuery()){if(!rs.next())throw new SQLException("Active user not found.");}
                }
                MeterReading old=null;
                try(PreparedStatement p=c.prepareStatement("SELECT * FROM meter_readings WHERE user_id=? AND is_deleted=0 FOR UPDATE")) {
                    p.setInt(1,user);
                    try(ResultSet rs=p.executeQuery()){
                        while(rs.next()){
                            MeterReading r=mapReading(rs);
                            if(r.getReadingId()==id){old=r;continue;}
                            if(reading!=null && (r.getReadingDate().equals(reading.getReadingDate())
                                || (r.getReadingDate().isBefore(reading.getReadingDate()) && r.getReadingValue()>reading.getReadingValue())
                                || (r.getReadingDate().isAfter(reading.getReadingDate()) && r.getReadingValue()<reading.getReadingValue())))
                                throw new SQLException("Duplicate date or inconsistent cumulative reading.");
                        }
                    }
                }
                if(!action.equals("ADD") && old==null){c.rollback();return false;}
                if(reading!=null && (reading.getReadingDate()==null || reading.getReadingDate().isAfter(java.time.LocalDate.now())
                    || reading.getReadingDate().getYear()<1000 || !Double.isFinite(reading.getReadingValue()) || reading.getReadingValue()<0
                    || reading.getReadingValue()>99999999.99 || java.math.BigDecimal.valueOf(reading.getReadingValue()).stripTrailingZeros().scale()>2))
                    throw new SQLException("Invalid reading date/value; use at most 2 decimal places.");
                if(action.equals("ADD")){
                    try(PreparedStatement p=c.prepareStatement("INSERT INTO meter_readings(user_id,reading_date,reading_value,note) VALUES(?,?,?,?)",java.sql.Statement.RETURN_GENERATED_KEYS)){
                        p.setInt(1,user);p.setDate(2,Date.valueOf(reading.getReadingDate()));p.setDouble(3,reading.getReadingValue());p.setString(4,reading.getNote());p.executeUpdate();
                        try(ResultSet rs=p.getGeneratedKeys()){if(!rs.next())throw new SQLException("Missing reading ID");id=rs.getInt(1);}
                    }
                } else if(action.equals("UPDATE")){
                    try(PreparedStatement p=c.prepareStatement("UPDATE meter_readings SET reading_date=?,reading_value=?,note=? WHERE reading_id=? AND user_id=? AND is_deleted=0")){
                        p.setDate(1,Date.valueOf(reading.getReadingDate()));p.setDouble(2,reading.getReadingValue());p.setString(3,reading.getNote());p.setInt(4,id);p.setInt(5,user);p.executeUpdate();
                    }
                } else {
                    try(PreparedStatement p=c.prepareStatement("UPDATE meter_readings SET is_deleted=1 WHERE reading_id=? AND user_id=? AND is_deleted=0")){
                        p.setInt(1,id);p.setInt(2,user);p.executeUpdate();
                    }
                }
                try(PreparedStatement p=c.prepareStatement("INSERT INTO reading_audit(reading_id,user_id,action,reason,old_date,old_value,old_note,new_date,new_value,new_note) VALUES(?,?,?,?,?,?,?,?,?,?)")){
                    p.setInt(1,id);p.setInt(2,user);p.setString(3,action);p.setString(4,reason.trim());
                    auditFields(p,5,old);auditFields(p,8,reading);p.executeUpdate();
                }
                c.commit();return true;
            }catch(SQLException|RuntimeException ex){c.rollback();throw ex;}
        }
    }
    private void auditFields(PreparedStatement p,int index,MeterReading r) throws SQLException {
        if(r==null){p.setNull(index,java.sql.Types.DATE);p.setNull(index+1,java.sql.Types.DECIMAL);p.setNull(index+2,java.sql.Types.VARCHAR);}
        else {p.setDate(index,Date.valueOf(r.getReadingDate()));p.setDouble(index+1,r.getReadingValue());p.setString(index+2,r.getNote());}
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