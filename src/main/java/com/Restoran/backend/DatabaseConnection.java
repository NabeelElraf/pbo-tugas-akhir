package com.Restoran.backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection{

    private static final String URL = "jdbc:mysql://localhost:3307/reservasi_resto";

    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    private DatabaseConnection() {
        
    }

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
            URL,USERNAME,PASSWORD
        );
    }
}