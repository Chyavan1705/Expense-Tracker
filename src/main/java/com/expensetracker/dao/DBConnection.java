package com.expensetracker.dao;

import java.sql.*;

public class DBConnection {

    private static final String DB_URL = "jdbc:sqlite:expense_tracker.db";
    private static Connection connection;

    public static Connection get() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(DB_URL);
                connection.createStatement().execute("PRAGMA foreign_keys = ON");
            }
            return connection;
        } catch (Exception e) {
            throw new RuntimeException("Failed to connect to database: " + e.getMessage(), e);
        }
    }

    public static void initSchema() {
        try (Statement st = get().createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id         INTEGER PRIMARY KEY AUTOINCREMENT,
                    first_name TEXT    NOT NULL,
                    last_name  TEXT    NOT NULL,
                    username   TEXT    NOT NULL UNIQUE,
                    password   TEXT    NOT NULL,
                    created_at TEXT    DEFAULT (datetime('now'))
                )
            """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS categories (
                    id   INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT    NOT NULL,
                    type TEXT    NOT NULL
                )
            """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS transactions (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    amount      REAL    NOT NULL,
                    category_id INTEGER NOT NULL,
                    type        TEXT    NOT NULL,
                    date        TEXT    NOT NULL,
                    description TEXT,
                    FOREIGN KEY (category_id) REFERENCES categories(id)
                )
            """);

        } catch (SQLException e) {
            throw new RuntimeException("Schema initialization failed: " + e.getMessage(), e);
        }
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
