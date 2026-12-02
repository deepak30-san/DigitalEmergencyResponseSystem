
package com.emergency.model;

public class Incident {

    private int incidentId;
    private String reporterName;
    private String category;
    private String location;
    private String description;
    private String priority;
    private String status;

    public Incident(int incidentId, String reporterName,
                    String category, String location,
                    String description, String priority) {

        this.incidentId = incidentId;
        this.reporterName = reporterName;
        this.category = category;
        this.location = location;
        this.description = description;
        this.priority = priority;
        this.status = "Pending";
    }

    public int getIncidentId() {
        return incidentId;
    }

    public String getReporterName() {
        return reporterName;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
