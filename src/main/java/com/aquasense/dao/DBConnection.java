package com.aquasense.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a connection to the AquaSense MySQL database. */
public class DBConnection {
    private static final String SERVER = "jdbc:mysql://localhost:3306/";
    private static boolean demoMode=false;
    public static boolean isDemoMode() { return demoMode; }
    public static void enableDemoMode() { demoMode=true; }
    public static String databaseName() { return demoMode ? "aquasense_demo" : "aquasense"; }
    static Connection serverConnection() throws SQLException {
        return DriverManager.getConnection(SERVER, USER, PASSWORD);
    }
    private static final String USER = "root";
    private static final String PASSWORD = "";   // XAMPP default is empty

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(SERVER+databaseName(), USER, PASSWORD);
    }
}