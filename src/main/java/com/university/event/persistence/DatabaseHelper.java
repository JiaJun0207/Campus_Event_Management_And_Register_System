package com.university.event.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseHelper {
    private static final String URL = "jdbc:sqlite:campus_event.db";

    static {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Enable foreign keys
            stmt.execute("PRAGMA foreign_keys = ON");

            // 1) Create Event table if it doesn't exist
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS Event (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  name TEXT NOT NULL," +
                "  date TEXT NOT NULL," +
                "  venue TEXT NOT NULL," +
                "  type TEXT NOT NULL," +
                "  capacity INTEGER NOT NULL," +
                "  baseFee REAL NOT NULL" +
                ")"
            );

            // 2) Create Registration table if it doesn't exist (with status column)
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS Registration (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  eventId INTEGER NOT NULL," +
                "  participantId TEXT NOT NULL," +
                "  participantName TEXT NOT NULL," +
                "  role TEXT NOT NULL," +
                "  services TEXT," +
                "  timestamp TEXT NOT NULL," +
                "  status TEXT NOT NULL DEFAULT 'Active'," +
                "  FOREIGN KEY(eventId) REFERENCES Event(id)" +
                ")"
            );

            // 3) If the existing Registration table lacked the status column, add it now
            try {
                stmt.executeUpdate(
                    "ALTER TABLE Registration " +
                    "ADD COLUMN status TEXT NOT NULL DEFAULT 'Active'"
                );
            } catch (SQLException ignored) {
                // ignore error if column already exists
            }

        } catch (SQLException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}




