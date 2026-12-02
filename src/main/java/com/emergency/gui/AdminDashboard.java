package com.emergency.gui;

import com.emergency.model.Incident;
import com.emergency.service.IncidentService;
import com.emergency.service.IncidentCSVExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class AdminDashboard extends JFrame {

    private final IncidentService incidentService;
    private JTable incidentTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JComboBox<String> priorityFilter;
    private JComboBox<String> statusFilter;

    private JLabel totalValue;
    private JLabel pendingValue;
    private JLabel progressValue;
    private JLabel resolvedValue;

    private final Color background = new Color(240, 244, 249);
    private final Color sidebarColor = new Color(13, 24, 42);
    private final Color accent = new Color(35, 135, 235);
    private final Color textColor = new Color(35, 48, 65);

    public AdminDashboard() {

        incidentService = new IncidentService();

        setTitle("Emergency Response - Admin Dashboard");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 650));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(background);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(sidebarColor);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 20, 25, 20));

        JLabel brand = new JLabel("<html>EMERGENCY<br>RESPONSE</html>");
        brand.setFont(new Font("Arial", Font.BOLD, 21));
        brand.setForeground(Color.WHITE);

        JLabel menuTitle = new JLabel("MAIN MENU");
        menuTitle.setFont(new Font("Arial", Font.BOLD, 11));
        menuTitle.setForeground(new Color(130, 155, 185));

        JButton dashboardButton = createSidebarButton("Dashboard");
        JButton reportsButton = createSidebarButton("Incident Reports");
        JButton logoutButton = createSidebarButton("Logout");

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(55));
        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(dashboardButton);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(reportsButton);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutButton);

        dashboardButton.addActionListener(e -> loadIncidents());
        reportsButton.addActionListener(e -> loadIncidents());

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        // MAIN CONTENT
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(background);
        content.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel heading = new JLabel("Dashboard Overview");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(textColor);

        JLabel subheading = new JLabel(
                "Monitor and manage emergency incidents"
        );
        subheading.setFont(new Font("Arial", Font.PLAIN, 13));
        subheading.setForeground(Color.GRAY);

        JPanel headingPanel = new JPanel();
        headingPanel.setOpaque(false);
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(5));
        headingPanel.add(subheading);

        header.add(headingPanel, BorderLayout.WEST);

        // STATISTICS CARDS
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setOpaque(false);

        totalValue = new JLabel("0");
        pendingValue = new JLabel("0");
        progressValue = new JLabel("0");
        resolvedValue = new JLabel("0");

        statsPanel.add(createStatCard("TOTAL INCIDENTS", totalValue,
                new Color(35, 135, 235)));
        statsPanel.add(createStatCard("PENDING", pendingValue,
                new Color(235, 160, 45)));
        statsPanel.add(createStatCard("IN PROGRESS", progressValue,
                new Color(135, 95, 220)));
        statsPanel.add(createStatCard("RESOLVED", resolvedValue,
                new Color(35, 165, 115)));

        // INCIDENT TABLE
        String[] columns = {
            "ID", "Reporter", "Category", "Location",
            "Description", "Priority", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        incidentTable = new JTable(tableModel);
        incidentTable.setRowHeight(35);
        incidentTable.setFont(new Font("Arial", Font.PLAIN, 13));
        incidentTable.setForeground(textColor);
        incidentTable.setBackground(Color.WHITE);
        incidentTable.setSelectionBackground(new Color(210, 230, 250));
        incidentTable.setSelectionForeground(Color.BLACK);
        incidentTable.setGridColor(new Color(230, 235, 242));
        incidentTable.setShowVerticalLines(false);

        sorter = new TableRowSorter<>(tableModel);
        incidentTable.setRowSorter(sorter);

        JTableHeader tableHeader = incidentTable.getTableHeader();
        tableHeader.setFont(new Font("Arial", Font.BOLD, 12));
        tableHeader.setBackground(new Color(225, 233, 243));
        tableHeader.setForeground(textColor);
        tableHeader.setPreferredSize(new Dimension(0, 40));

        JScrollPane scrollPane = new JScrollPane(incidentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(220, 228, 238)));

        JPanel tablePanel = new JPanel(new BorderLayout(0, 12));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new EmptyBorder(18, 18, 18, 18));

        // TABLE HEADING AND BUTTONS
        JPanel tableHeading = new JPanel(new BorderLayout());
        tableHeading.setOpaque(false);

        JLabel tableTitle = new JLabel("Incident Reports");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tableTitle.setForeground(textColor);

        JButton refreshButton = createButton("Refresh", accent);
        JButton updateButton = createButton("Update Status",
                new Color(35, 165, 115));
        JButton exportButton = createButton("Export CSV",
                new Color(35, 115, 150));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(refreshButton);
        actions.add(updateButton);
        actions.add(exportButton);

        tableHeading.add(tableTitle, BorderLayout.WEST);
        tableHeading.add(actions, BorderLayout.EAST);

        // SEARCH AND FILTERS
        JPanel filterPanel = new JPanel(new GridLayout(2, 4, 10, 7));
        filterPanel.setOpaque(false);

        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 220, 232)),
                new EmptyBorder(8, 10, 8, 10)
        ));

        categoryFilter = new JComboBox<>(new String[]{
            "All Categories", "Medical", "Fire", "Accident", "Security"
        });

        priorityFilter = new JComboBox<>(new String[]{
            "All Priorities", "Low", "Medium", "High", "Critical"
        });

        statusFilter = new JComboBox<>(new String[]{
            "All Statuses", "Pending", "In Progress", "Resolved"
        });

        styleFilter(categoryFilter);
        styleFilter(priorityFilter);
        styleFilter(statusFilter);

        filterPanel.add(createFilterLabel("SEARCH INCIDENTS"));
        filterPanel.add(createFilterLabel("CATEGORY"));
        filterPanel.add(createFilterLabel("PRIORITY"));
        filterPanel.add(createFilterLabel("STATUS"));

        filterPanel.add(searchField);
        filterPanel.add(categoryFilter);
        filterPanel.add(priorityFilter);
        filterPanel.add(statusFilter);

        JPanel tableTop = new JPanel();
        tableTop.setOpaque(false);
        tableTop.setLayout(new BoxLayout(tableTop, BoxLayout.Y_AXIS));

        tableTop.add(tableHeading);
        tableTop.add(Box.createVerticalStrut(15));
        tableTop.add(filterPanel);

        tablePanel.add(tableTop, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // FILTER ACTIONS
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilters();
            }
        });

        categoryFilter.addActionListener(e -> applyFilters());
        priorityFilter.addActionListener(e -> applyFilters());
        statusFilter.addActionListener(e -> applyFilters());

        refreshButton.addActionListener(e -> loadIncidents());
        updateButton.addActionListener(e -> updateStatus());
        exportButton.addActionListener(e -> exportCSV());

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);
        center.add(statsPanel, BorderLayout.NORTH);
        center.add(tablePanel, BorderLayout.CENTER);

        content.add(header, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);

        loadIncidents();
        setVisible(true);
    }

    private JButton createSidebarButton(String text) {

        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(180, 42));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBackground(new Color(29, 47, 70));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private JPanel createStatCard(String title, JLabel value, Color color) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, color),
                new EmptyBorder(15, 15, 15, 10)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 11));
        titleLabel.setForeground(Color.GRAY);

        value.setFont(new Font("Arial", Font.BOLD, 30));
        value.setForeground(textColor);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(value);

        return card;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 16, 10, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private JLabel createFilterLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 10));
        label.setForeground(new Color(100, 115, 135));

        return label;
    }

    private void styleFilter(JComboBox<String> combo) {

        combo.setFont(new Font("Arial", Font.PLAIN, 12));
        combo.setBackground(Color.WHITE);
        combo.setForeground(textColor);
    }

    private void loadIncidents() {

        tableModel.setRowCount(0);

        ArrayList<Incident> incidents = incidentService.getAllIncidents();

        int pending = 0;
        int inProgress = 0;
        int resolved = 0;

        for (Incident incident : incidents) {

            Object[] row = {
                incident.getIncidentId(),
                incident.getReporterName(),
                incident.getCategory(),
                incident.getLocation(),
                incident.getDescription(),
                incident.getPriority(),
                incident.getStatus()
            };

            tableModel.addRow(row);

            if ("Pending".equalsIgnoreCase(incident.getStatus())) {
                pending++;
            } else if ("In Progress".equalsIgnoreCase(incident.getStatus())) {
                inProgress++;
            } else if ("Resolved".equalsIgnoreCase(incident.getStatus())) {
                resolved++;
            }
        }

        totalValue.setText(String.valueOf(incidents.size()));
        pendingValue.setText(String.valueOf(pending));
        progressValue.setText(String.valueOf(inProgress));
        resolvedValue.setText(String.valueOf(resolved));

        applyFilters();
    }

    private void applyFilters() {

        if (sorter == null) {
            return;
        }

        ArrayList<RowFilter<DefaultTableModel, Integer>> filters =
                new ArrayList<>();

        String search = searchField.getText().trim();

        if (!search.isEmpty()) {
            filters.add(RowFilter.regexFilter(
                    "(?i)" + Pattern.quote(search)
            ));
        }

        String category = (String) categoryFilter.getSelectedItem();

        if (category != null && !category.equals("All Categories")) {
            filters.add(RowFilter.regexFilter(
                    "^" + Pattern.quote(category) + "$", 2
            ));
        }

        String priority = (String) priorityFilter.getSelectedItem();

        if (priority != null && !priority.equals("All Priorities")) {
            filters.add(RowFilter.regexFilter(
                    "^" + Pattern.quote(priority) + "$", 5
            ));
        }

        String status = (String) statusFilter.getSelectedItem();

        if (status != null && !status.equals("All Statuses")) {
            filters.add(RowFilter.regexFilter(
                    "^" + Pattern.quote(status) + "$", 6
            ));
        }

        if (filters.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        }
    }

    // EXPORT INCIDENTS TO CSV FILE
    private void exportCSV() {

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Incident Reports");

        fileChooser.setSelectedFile(
                new File("Emergency_Incident_Reports.csv")
        );

        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File file = fileChooser.getSelectedFile();

            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }

            int confirm = JOptionPane.YES_OPTION;

            if (file.exists()) {
                confirm = JOptionPane.showConfirmDialog(
                        this,
                        "This file already exists. Replace it?",
                        "Confirm Overwrite",
                        JOptionPane.YES_NO_OPTION
                );
            }

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            try {
                IncidentCSVExporter exporter = new IncidentCSVExporter();

                exporter.exportIncidents(
                        incidentService.getAllIncidents(), file
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Incident reports exported successfully!\n"
                        + file.getAbsolutePath(),
                        "Export Complete",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not export reports: " + e.getMessage(),
                        "Export Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void updateStatus() {

        int selectedRow = incidentTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an incident first.");
            return;
        }

        int modelRow = incidentTable.convertRowIndexToModel(selectedRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);

        String[] statuses = {"Pending", "In Progress", "Resolved"};

        String status = (String) JOptionPane.showInputDialog(
                this,
                "Select new incident status:",
                "Update Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statuses,
                statuses[0]
        );

        if (status != null) {

            boolean updated = incidentService.updateIncidentStatus(id, status);

            loadIncidents();

            if (updated) {
                JOptionPane.showMessageDialog(this,
                        "Incident status updated successfully!");
            }
        }
    }
}
