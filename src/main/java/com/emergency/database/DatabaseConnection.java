package com.emergency.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:emergency.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {

        String sql = "CREATE TABLE IF NOT EXISTS incidents ("
                + "incident_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "reporter_name TEXT NOT NULL,"
                + "category TEXT NOT NULL,"
                + "location TEXT NOT NULL,"
                + "description TEXT NOT NULL,"
                + "priority TEXT NOT NULL,"
                + "status TEXT NOT NULL DEFAULT 'Pending'"
                + ")";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);
            System.out.println("Database connected successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
