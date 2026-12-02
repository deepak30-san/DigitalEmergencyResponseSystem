package com.emergency.service;

import com.emergency.model.Incident;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class IncidentCSVExporter {

    public void exportIncidents(ArrayList<Incident> incidents, File file)
            throws IOException {

        try (FileWriter writer = new FileWriter(file)) {

            writer.write("Incident ID,Reporter,Category,Location,"
                    + "Description,Priority,Status\n");

            for (Incident incident : incidents) {

                writer.write(
                        incident.getIncidentId() + ","
                        + escapeCSV(incident.getReporterName()) + ","
                        + escapeCSV(incident.getCategory()) + ","
                        + escapeCSV(incident.getLocation()) + ","
                        + escapeCSV(incident.getDescription()) + ","
                        + escapeCSV(incident.getPriority()) + ","
                        + escapeCSV(incident.getStatus())
                        + "\n"
                );
            }
        }
    }

    private String escapeCSV(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
