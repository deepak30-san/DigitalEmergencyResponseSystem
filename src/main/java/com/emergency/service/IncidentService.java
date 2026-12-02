package com.emergency.service;

import com.emergency.model.Incident;
import com.emergency.dao.IncidentDAO;
import java.sql.SQLException;
import java.util.ArrayList;

public class IncidentService {

    private final IncidentDAO incidentDAO = new IncidentDAO();

    public void addIncident(String reporterName,
                            String category,
                            String location,
                            String description,
                            String priority) {

        Incident incident = new Incident(
                0, reporterName, category,
                location, description, priority
        );

        try {
            incidentDAO.addIncident(incident);
        } catch (SQLException e) {
            throw new RuntimeException("Could not save incident.", e);
        }
    }

    public ArrayList<Incident> getAllIncidents() {

        try {
            return incidentDAO.getAllIncidents();
        } catch (SQLException e) {
            throw new RuntimeException("Could not load incidents.", e);
        }
    }

    public Incident getIncidentById(int id) {

        for (Incident incident : getAllIncidents()) {
            if (incident.getIncidentId() == id) {
                return incident;
            }
        }

        return null;
    }

    public boolean updateIncidentStatus(int id, String newStatus) {

        try {
            return incidentDAO.updateIncidentStatus(id, newStatus);
        } catch (SQLException e) {
            throw new RuntimeException("Could not update incident.", e);
        }
    }

    public int getTotalIncidents() {
        return getAllIncidents().size();
    }
}
