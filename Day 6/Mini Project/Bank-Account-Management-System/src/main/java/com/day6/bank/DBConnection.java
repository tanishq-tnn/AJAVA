package com.day6.bank;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centralised MySQL connection configuration. */
public final class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/bankdb?useSSL=false&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("MYSQL_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("MYSQL_USER", DEFAULT_USER);
        String password = System.getenv().getOrDefault("MYSQL_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }
}
