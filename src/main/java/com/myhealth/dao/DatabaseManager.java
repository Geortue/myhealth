package com.myhealth.dao;

import java.sql.*;

/**
 * Singleton class that manages the SQLite database connection.
 * Ensures only one connection exists throughout the application lifecycle.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:myhealth.db";
    private static DatabaseManager instance;
    private Connection connection;

    /**
     * Private constructor — creates the connection and initialises tables.
     */
    private DatabaseManager() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true);
            createTables();
            System.out.println("Database connected successfully.");
        } catch (SQLException e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
        }
    }

    /**
     * Returns the single instance of DatabaseManager.
     * Creates it if it doesn't exist yet.
     *
     * @return the singleton DatabaseManager instance
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Returns the active database connection.
     *
     * @return the SQLite Connection object
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Creates the users and health_records tables if they don't already exist.
     * Called once on first connection.
     */
    private void createTables() {
        String createUsers = """
                CREATE TABLE IF NOT EXISTS users (
                    id         INTEGER PRIMARY KEY AUTOINCREMENT,
                    username   TEXT    NOT NULL UNIQUE,
                    password   TEXT    NOT NULL,
                    first_name TEXT    NOT NULL,
                    last_name  TEXT    NOT NULL
                );
                """;

        String createRecords = """
                CREATE TABLE IF NOT EXISTS health_records (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id        INTEGER NOT NULL,
                    weight         REAL,
                    temperature    REAL,
                    blood_pressure TEXT,
                    note           TEXT,
                    record_date    TEXT    NOT NULL,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                );
                """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createRecords);
            System.out.println("Tables initialised.");
        } catch (SQLException e) {
            System.err.println("Failed to create tables: " + e.getMessage());
        }
    }

    /**
     * Closes the database connection.
     * Call this when the application exits.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Failed to close connection: " + e.getMessage());
        }
    }
}