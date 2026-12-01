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
 * Central place for creating JDBC connections to the Supabase (PostgreSQL) database.
 * Credentials are read from a db.properties file in the working directory
 * (see db.properties.example) so no secrets are hard-coded or committed to GitHub.
 */
public final class DBConnection {

    private static final Properties CONFIG = new Properties();

    static {
        CONFIG.setProperty("db.url", "jdbc:postgresql://localhost:5432/postgres");
        CONFIG.setProperty("db.user", "postgres");
        CONFIG.setProperty("db.password", "");

        File file = new File("db.properties");
        if (file.exists()) {
            try (InputStream in = new FileInputStream(file)) {
                CONFIG.load(in);
            } catch (IOException e) {
                System.err.println("Could not read db.properties, using defaults: " + e.getMessage());
            }
        }
    }

    private DBConnection() {
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.user"),
                CONFIG.getProperty("db.password"));
    }
}
