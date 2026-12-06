package com.aquasense.main;

import com.aquasense.dao.DBConnection;
import java.sql.Connection;

/** Starting point of AquaSense. */
public class Main {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("Connected to AquaSense database!");
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}