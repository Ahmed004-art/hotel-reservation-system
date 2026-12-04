package com.hotel.db;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Central place for the connection to the Supabase (PostgreSQL) database.
 *
 * Credentials are read from db.properties in the project folder (see db.properties.example),
 * so no secrets are hard-coded or committed to GitHub.
 *
 * One connection is opened and REUSED. Opening a new SSL connection to the cloud for every
 * query would make every click slow. If the connection drops (Wi-Fi change, idle timeout),
 * {@link #withRetry(SqlWork)} reconnects automatically and tries once more.
 */
public final class DBConnection {

    /** A unit of database work that needs a connection. */
    @FunctionalInterface
    public interface SqlWork<T> {
        T run(Connection connection) throws SQLException;
    }

    private static final Properties CONFIG = new Properties();
    private static Connection shared;

    static {
        CONFIG.setProperty("db.url", "jdbc:postgresql://localhost:5432/postgres");
        CONFIG.setProperty("db.user", "postgres");
        CONFIG.setProperty("db.password", "");

        File file = new File("db.properties");
        if (file.exists()) {
            try (InputStream in = new FileInputStream(file)) {
                CONFIG.load(in);
            } catch (IOException e) {
                System.err.println("Could not read db.properties: " + e.getMessage());
            }
        } else {
            System.err.println("db.properties not found in " + new File(".").getAbsolutePath()
                    + " - copy db.properties.example to db.properties and fill in your Supabase details.");
        }
    }

    private DBConnection() {
    }

    /** Returns the shared connection, opening it if needed. */
    public static synchronized Connection get() throws SQLException {
        if (shared == null || shared.isClosed()) {
            Properties props = new Properties();
            props.setProperty("user", CONFIG.getProperty("db.user").trim());
            props.setProperty("password", CONFIG.getProperty("db.password"));
            props.setProperty("connectTimeout", "10");      // seconds
            props.setProperty("socketTimeout", "30");       // seconds
            props.setProperty("ApplicationName", "Hotel Reservation System");
            shared = DriverManager.getConnection(CONFIG.getProperty("db.url").trim(), props);
        }
        return shared;
    }

    /** Runs database work; on a broken connection (SQLState 08xxx) reconnects and retries once. */
    public static <T> T withRetry(SqlWork<T> work) throws SQLException {
        try {
            return work.run(get());
        } catch (SQLException e) {
            if (!isConnectionProblem(e)) {
                throw e;
            }
            reset();
            return work.run(get());
        }
    }

    public static synchronized void reset() {
        if (shared != null) {
            try {
                shared.close();
            } catch (SQLException ignored) {
                // already broken
            }
        }
        shared = null;
    }

    private static boolean isConnectionProblem(SQLException e) {
        String state = e.getSQLState();
        return state != null && state.startsWith("08");
    }
}
