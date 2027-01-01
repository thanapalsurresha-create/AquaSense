package com.aquasense.dao;

import java.sql.*;
import java.time.*;
import com.aquasense.util.PasswordHash;

/** Explicit --demo only. Never reads or changes the group's aquasense database.
 * Fictional accounts and prior readings are created once; later runs preserve edits.
 */
public final class DemoDataSetup {
    private DemoDataSetup() {}
    public static final String DEMO_PASSWORD="Demo123!";
    public static void ensure() throws SQLException {
        if(!DBConnection.isDemoMode()) throw new SQLException("Demo mode is not enabled.");
        try(Connection server=DBConnection.serverConnection(); Statement s=server.createStatement()) {
            s.executeUpdate("CREATE DATABASE IF NOT EXISTS aquasense_demo");
        }
        try(Connection c=DBConnection.getConnection(); Statement s=c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS users ( user_id INT AUTO_INCREMENT PRIMARY KEY, full_name VARCHAR(100) NOT NULL, email VARCHAR(100) NOT NULL UNIQUE, password VARCHAR(255) NOT NULL, role ENUM('HOUSEHOLD', 'ADMIN') NOT NULL DEFAULT 'HOUSEHOLD', household_size INT DEFAULT 1, state VARCHAR(50), baseline_usage DECIMAL(10,2) DEFAULT 0, baseline_month DATE NULL, is_deleted TINYINT(1) NOT NULL DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS meter_readings ( reading_id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, reading_date DATE NOT NULL, reading_value DECIMAL(10,2) NOT NULL, note VARCHAR(255), is_deleted TINYINT(1) NOT NULL DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (user_id) REFERENCES users(user_id) ) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS tariff_rates ( tariff_id INT AUTO_INCREMENT PRIMARY KEY, state VARCHAR(50) NOT NULL, min_usage DECIMAL(10,2) NOT NULL, max_usage DECIMAL(10,2), rate_per_m3 DECIMAL(6,2) NOT NULL, is_deleted TINYINT(1) NOT NULL DEFAULT 0, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP ) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS alerts ( alert_id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, alert_date DATE NOT NULL, projected_usage DECIMAL(10,2) NOT NULL, last_month_usage DECIMAL(10,2) NOT NULL, message VARCHAR(255), is_deleted TINYINT(1) NOT NULL DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (user_id) REFERENCES users(user_id) ) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS demo_seed (id INT PRIMARY KEY, seeded_month DATE NOT NULL) ENGINE=InnoDB");
            try(ResultSet r=s.executeQuery("SELECT id FROM demo_seed WHERE id=1")) { if(r.next()) return; }
            try(ResultSet r=s.executeQuery("SELECT COUNT(*) FROM users")) { r.next(); if(r.getInt(1)>0) throw new SQLException("Demo database already has accounts without a seed marker. No existing data was modified."); }
            c.setAutoCommit(false);
            try {
                LocalDate today=LocalDate.now();
                YearMonth month=YearMonth.from(today);
                try(PreparedStatement p=c.prepareStatement("INSERT INTO demo_seed(id,seeded_month) VALUES(1,?)")) {
                    p.setDate(1,Date.valueOf(month.atDay(1)));p.executeUpdate();
                }
                s.executeUpdate("INSERT INTO tariff_rates(state,min_usage,max_usage,rate_per_m3) VALUES ('Melaka',0,20,0.94),('Melaka',20,35,1.69),('Melaka',35,NULL,2.26)");
                createUser(c,"Demo Admin","admin","ADMIN",1);
                int ali=createUser(c,"Ali (Demo)","ali","HOUSEHOLD",4);
                int ramu=createUser(c,"Ramu (Demo)","ramu","HOUSEHOLD",2);
                int chong=createUser(c,"Chong (Demo)","chong","HOUSEHOLD",5);
                seedReadings(c,ali,month,today,1000,new int[]{18,20,22,18,22,25},-1);
                seedReadings(c,ramu,month,today,500,new int[]{10,12,11,8,13,18},0.5);
                seedReadings(c,chong,month,today,2000,new int[]{30,32,35,32,34,40},1.0);
                c.commit();
            } catch(SQLException|RuntimeException ex) { c.rollback(); throw ex; }
        }
    }
    private static int createUser(Connection c,String name,String email,String role,int size) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("INSERT INTO users(full_name,email,password,role,household_size,state) VALUES(?,?,?,?,?,'Melaka')",Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1,name);p.setString(2,email+".demo@aquasense.test");p.setString(3,PasswordHash.hash(DEMO_PASSWORD));p.setString(4,role);p.setInt(5,size);
            p.executeUpdate();
            try(ResultSet r=p.getGeneratedKeys()){if(!r.next()) throw new SQLException("Demo user ID missing"); return r.getInt(1);}
        }
    }
    private static void seedReadings(Connection c,int id,YearMonth month,LocalDate today,double start,int[] usage,double daily) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("INSERT INTO meter_readings(user_id,reading_date,reading_value,note) VALUES(?,?,?,?)")) {
            add(p,id,month.minusMonths(7).atEndOfMonth(),start,"Fictional starting meter reading");
            double value=start;
            for(int i=0;i<usage.length;i++){
                value+=usage[i];
                add(p,id,month.minusMonths(6-i).atEndOfMonth(),value,"Fictional month-end reading");
            }
            if(daily>=0) add(p,id,today,value+today.getDayOfMonth()*daily,"Fictional current-month reading");
            p.executeBatch();
        }
    }
    private static void add(PreparedStatement p,int user,LocalDate date,double value,String note)throws SQLException {
        p.setInt(1,user);p.setDate(2,Date.valueOf(date));p.setDouble(3,value);p.setString(4,note);p.addBatch();
    }
}
