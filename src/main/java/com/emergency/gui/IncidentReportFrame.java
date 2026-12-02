package com.emergency.gui;

import com.emergency.service.IncidentService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class IncidentReportFrame extends JFrame {

    private JTextField reporterField;
    private JTextField locationField;
    private JTextArea descriptionArea;
    private JComboBox<String> categoryBox;
    private JComboBox<String> priorityBox;

    private final IncidentService incidentService;

    private final Color background = new Color(13, 24, 42);
    private final Color panelColor = new Color(24, 39, 61);
    private final Color accent = new Color(35, 135, 235);

    public IncidentReportFrame() {

        incidentService = new IncidentService();

        setTitle("Emergency Response - Report Incident");
        setSize(850, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(background);
        mainPanel.setBorder(new EmptyBorder(25, 40, 25, 40));

        // HEADER
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel brand = new JLabel("EMERGENCY RESPONSE SYSTEM");
        brand.setFont(new Font("Arial", Font.BOLD, 13));
        brand.setForeground(new Color(80, 170, 255));

        JLabel title = new JLabel("Report an Emergency");
        title.setFont(new Font("Arial", Font.BOLD, 29));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Provide the details below so your incident can be reviewed."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(175, 190, 210));

        header.add(brand);
        header.add(Box.createVerticalStrut(15));
        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        // FORM
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(panelColor);
        formPanel.setBorder(new EmptyBorder(30, 35, 30, 35));

        reporterField = createField();
        locationField = createField();

        categoryBox = new JComboBox<>(
                new String[]{"Medical", "Fire", "Accident", "Security"}
        );

        priorityBox = new JComboBox<>(
                new String[]{"Low", "Medium", "High", "Critical"}
        );

        styleCombo(categoryBox);
        styleCombo(priorityBox);

        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBackground(new Color(35, 52, 76));
        descriptionArea.setForeground(Color.WHITE);
        descriptionArea.setCaretColor(Color.WHITE);
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 14));
        descriptionArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setBorder(
                BorderFactory.createLineBorder(new Color(65, 85, 115))
        );
        descriptionScroll.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 110)
        );
        descriptionScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        addFormField(formPanel, "REPORTER NAME", reporterField);
        addFormField(formPanel, "EMERGENCY CATEGORY", categoryBox);
        addFormField(formPanel, "LOCATION", locationField);
        addFormField(formPanel, "PRIORITY LEVEL", priorityBox);
        addFormField(formPanel, "INCIDENT DESCRIPTION", descriptionScroll);

        // BUTTONS
        JButton submitButton = new JButton("SUBMIT EMERGENCY REPORT");
        submitButton.setBackground(accent);
        submitButton.setForeground(Color.WHITE);
        submitButton.setFont(new Font("Arial", Font.BOLD, 13));
        submitButton.setFocusPainted(false);
        submitButton.setBorder(new EmptyBorder(13, 20, 13, 20));
        submitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton logoutButton = new JButton("LOGOUT");
        logoutButton.setBackground(new Color(55, 70, 90));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 12));
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(new EmptyBorder(13, 20, 13, 20));
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(submitButton);
        buttonPanel.add(logoutButton);

        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(buttonPanel);

        submitButton.addActionListener(e -> submitIncident());

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    private JTextField createField() {

        JTextField field = new JTextField();

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setBackground(new Color(35, 52, 76));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Arial", Font.PLAIN, 14));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 85, 115)),
                new EmptyBorder(5, 10, 5, 10)
        ));

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        return field;
    }

    private void styleCombo(JComboBox<String> combo) {

        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        combo.setBackground(new Color(35, 52, 76));
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("Arial", Font.PLAIN, 14));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void addFormField(JPanel panel, String labelText, Component field) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 11));
        label.setForeground(new Color(155, 180, 210));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(8));
        panel.add(field);
        panel.add(Box.createVerticalStrut(20));
    }

    private void submitIncident() {

        String reporter = reporterField.getText().trim();
        String location = locationField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (reporter.isEmpty() || location.isEmpty()
                || description.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields!");
            return;
        }

        try {
            incidentService.addIncident(
                    reporter,
                    (String) categoryBox.getSelectedItem(),
                    location,
                    description,
                    (String) priorityBox.getSelectedItem()
            );

            JOptionPane.showMessageDialog(this,
                    "Emergency report submitted successfully!");

            reporterField.setText("");
            locationField.setText("");
            descriptionArea.setText("");

        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this,
                    "Could not submit report: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
