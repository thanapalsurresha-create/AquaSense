package com.aquasense.dao;
import java.sql.*;
/** Non-destructive upgrade. Existing readings, users, tariff drafts and alerts remain intact. */
public final class SchemaMigration {
    private SchemaMigration() {}
    public static void ensure() throws SQLException {
        try (Connection c=DBConnection.getConnection(); Statement s=c.createStatement()) {
            addColumn(c,s,"users","baseline_month","DATE NULL");
            addColumn(c,s,"alerts","source_key","VARCHAR(64) NULL");
            addColumn(c,s,"alerts","usage_month","DATE NULL");
            addColumn(c,s,"alerts","status","VARCHAR(16) NOT NULL DEFAULT 'LEGACY'");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS tariff_schedules (schedule_id INT AUTO_INCREMENT PRIMARY KEY, state VARCHAR(50) NOT NULL, effective_month DATE NOT NULL, minimum_charge DECIMAL(10,2) NOT NULL, UNIQUE(state,effective_month))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS tariff_schedule_blocks (block_id INT AUTO_INCREMENT PRIMARY KEY, schedule_id INT NOT NULL, min_usage DECIMAL(10,2) NOT NULL, max_usage DECIMAL(10,2), rate_per_m3 DECIMAL(6,2) NOT NULL, FOREIGN KEY(schedule_id) REFERENCES tariff_schedules(schedule_id))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS reading_audit (audit_id INT AUTO_INCREMENT PRIMARY KEY, reading_id INT NOT NULL, user_id INT NOT NULL, action VARCHAR(12) NOT NULL, reason VARCHAR(255) NOT NULL, old_date DATE, old_value DECIMAL(10,2), old_note VARCHAR(255), new_date DATE, new_value DECIMAL(10,2), new_note VARCHAR(255), changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(reading_id) REFERENCES meter_readings(reading_id), FOREIGN KEY(user_id) REFERENCES users(user_id))");
        }
        new TariffDAO().seedOriginalMelaka();
    }
    private static void addColumn(Connection c, Statement s,String table,String col,String type) throws SQLException {
        try(ResultSet rs=c.getMetaData().getColumns(c.getCatalog(),null,table,col)) { if(rs.next()) return; }
        s.executeUpdate("ALTER TABLE "+table+" ADD COLUMN "+col+" "+type);
    }
}
