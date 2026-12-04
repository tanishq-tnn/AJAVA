package com.day5.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralises MySQL connection configuration for the Student Management System.
 * Set MYSQL_URL, MYSQL_USER and MYSQL_PASSWORD as environment variables.
 */
public final class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/studentdb?useSSL=false&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";

    private DBConnection() {
        // Utility class
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("MYSQL_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("MYSQL_USER", DEFAULT_USER);
        String password = System.getenv().getOrDefault("MYSQL_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }
}
