package com.revature.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {
    private static final ConnectionFactory INSTANCE = new ConnectionFactory();

    private ConnectionFactory() {}

    public static ConnectionFactory getInstance() {
        return INSTANCE;
    }

    static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Missing configuration for " + name);
        }
        return value;
    }

    public Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(required("ERS_DB_URL"),
                    required("ERS_DB_USER"), required("ERS_DB_PASSWORD"));
        } catch (ClassNotFoundException | SQLException e) {
            throw new IllegalStateException("Database connection unavailable");
        }
    }
}
