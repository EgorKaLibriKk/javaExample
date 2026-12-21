package org.example.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
    private static final String DEFAULT_URL = "jdbc:sqlite:repair-service.db";
    private static final String URL = System.getProperty("repair.db.url", DEFAULT_URL);

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        // Explicitly load the SQLite JDBC driver in the web application's classloader.
        // This avoids relying solely on automatic JDBC service-provider discovery in Tomcat.
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver (org.sqlite.JDBC) is not available", e);
        }

        Connection connection = DriverManager.getConnection(URL);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        }
        return connection;
    }

    public static void initialize() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS clients (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        full_name TEXT NOT NULL,
                        phone TEXT NOT NULL UNIQUE,
                        email TEXT
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS devices (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        client_id INTEGER NOT NULL,
                        device_type TEXT NOT NULL,
                        brand TEXT NOT NULL,
                        model TEXT NOT NULL,
                        serial_number TEXT,
                        FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE RESTRICT
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS repair_orders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        device_id INTEGER NOT NULL,
                        problem_description TEXT NOT NULL,
                        status TEXT NOT NULL,
                        cost REAL NOT NULL DEFAULT 0,
                        technician_name TEXT,
                        created_at TEXT NOT NULL,
                        completed_at TEXT,
                        FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE RESTRICT
                    )
                    """);
            statement.execute("CREATE INDEX IF NOT EXISTS idx_devices_client_id ON devices(client_id)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_orders_device_id ON devices(id)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_orders_status ON repair_orders(status)");
        }
    }

    static IllegalStateException databaseError(String action, SQLException cause) {
        return new IllegalStateException("Ошибка БД при выполнении операции: " + action, cause);
    }
}
