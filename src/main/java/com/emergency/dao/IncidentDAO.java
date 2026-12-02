
package com.emergency.dao;

import com.emergency.database.DatabaseConnection;
import com.emergency.model.Incident;
import java.sql.*;
import java.util.ArrayList;

public class IncidentDAO {

    public void addIncident(Incident incident) throws SQLException {

        String sql = "INSERT INTO incidents "
                + "(reporter_name, category, location, description, priority, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, incident.getReporterName());
            statement.setString(2, incident.getCategory());
            statement.setString(3, incident.getLocation());
            statement.setString(4, incident.getDescription());
            statement.setString(5, incident.getPriority());
            statement.setString(6, incident.getStatus());

            statement.executeUpdate();
        }
    }

    public ArrayList<Incident> getAllIncidents() throws SQLException {

        ArrayList<Incident> incidents = new ArrayList<>();

        String sql = "SELECT * FROM incidents ORDER BY incident_id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Incident incident = new Incident(
                        result.getInt("incident_id"),
                        result.getString("reporter_name"),
                        result.getString("category"),
                        result.getString("location"),
                        result.getString("description"),
                        result.getString("priority")
                );

                incident.setStatus(result.getString("status"));
                incidents.add(incident);
            }
        }

        return incidents;
    }

    public boolean updateIncidentStatus(int id, String status)
            throws SQLException {

        String sql = "UPDATE incidents SET status = ? WHERE incident_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, id);

            return statement.executeUpdate() > 0;
        }
    }
}
