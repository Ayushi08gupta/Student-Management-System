package com.example.studentmanagement.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/student_management?serverTimezone=UTC";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String username = System.getenv("DB_USERNAME");
        String password = System.getenv("DB_PASSWORD");

        if (username == null || username.isBlank()) {
            throw new IllegalStateException(
                    "DB_USERNAME is not set. Set DB_USERNAME and DB_PASSWORD in your environment.");
        }
        if (password == null) {
            throw new IllegalStateException(
                    "DB_PASSWORD is not set. Set DB_USERNAME and DB_PASSWORD in your environment.");
        }

        return DriverManager.getConnection(url, username, password);
    }
}
