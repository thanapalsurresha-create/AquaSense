package com.aquasense.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a connection to the AquaSense MySQL database. */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/aquasense";
    private static final String USER = "root";
    private static final String PASSWORD = "";   // XAMPP default is empty

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}