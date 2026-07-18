package com.library.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides database connections for the Library Management System.
 *
 * This class centralizes JDBC connection details so DAO classes do not repeat
 * the database URL, username, and password.
 */
public final class DBConnection {

    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/library_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root123";

    private DBConnection() {
        // Utility class: object creation is not required.
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException exception) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-j jar to the project.", exception);
        }

        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
