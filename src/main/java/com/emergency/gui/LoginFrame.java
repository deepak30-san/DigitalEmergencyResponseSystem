package com.emergency.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;

    private final Color background = new Color(13, 24, 42);
    private final Color panelColor = new Color(24, 39, 61);
    private final Color accent = new Color(35, 135, 235);
    private final Color textColor = new Color(235, 242, 250);

    public LoginFrame() {

        setTitle("Digital Emergency Response & Management System");
        setSize(850, 570);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(background);

        // LEFT PANEL
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(background);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(100, 45, 50, 35));

        JLabel logo = new JLabel("EMERGENCY");
        logo.setFont(new Font("Arial", Font.BOLD, 17));
        logo.setForeground(new Color(80, 170, 255));

        JLabel title = new JLabel("<html>Response<br>Management<br>System</html>");
        title.setFont(new Font("Arial", Font.BOLD, 34));
        title.setForeground(Color.WHITE);

        JLabel description = new JLabel(
                "<html>Smart emergency reporting<br>"
                + "and response management.</html>"
        );
        description.setFont(new Font("Arial", Font.PLAIN, 15));
        description.setForeground(new Color(170, 190, 215));

        JLabel status = new JLabel("● SYSTEM READY");
        status.setFont(new Font("Arial", Font.BOLD, 13));
        status.setForeground(new Color(65, 210, 145));

        leftPanel.add(logo);
        leftPanel.add(Box.createVerticalStrut(35));
        leftPanel.add(title);
        leftPanel.add(Box.createVerticalStrut(25));
        leftPanel.add(description);
        leftPanel.add(Box.createVerticalStrut(45));
        leftPanel.add(status);

        // RIGHT PANEL
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(background);

        JPanel loginPanel = new JPanel();
        loginPanel.setLayout(new BoxLayout(loginPanel, BoxLayout.Y_AXIS));
        loginPanel.setBackground(panelColor);
        loginPanel.setBorder(new EmptyBorder(35, 35, 35, 35));

        loginPanel.setPreferredSize(new Dimension(340, 400));

        JLabel loginTitle = new JLabel("Welcome Back");
        loginTitle.setFont(new Font("Arial", Font.BOLD, 25));
        loginTitle.setForeground(Color.WHITE);
        loginTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Login to access your account");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(175, 190, 210));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        roleBox = new JComboBox<>(new String[]{"Reporter", "Admin"});

        styleField(usernameField);
        styleField(passwordField);

        roleBox.setMaximumSize(new Dimension(270, 38));
        roleBox.setBackground(new Color(35, 52, 76));
        roleBox.setForeground(Color.WHITE);
        roleBox.setFont(new Font("Arial", Font.PLAIN, 14));
        roleBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginButton = new JButton("SIGN IN");
        loginButton.setMaximumSize(new Dimension(270, 43));
        loginButton.setBackground(accent);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        loginButton.addActionListener(e -> validateLogin());

        loginPanel.add(loginTitle);
        loginPanel.add(Box.createVerticalStrut(8));
        loginPanel.add(subtitle);
        loginPanel.add(Box.createVerticalStrut(30));

        addLabel(loginPanel, "USERNAME");
        loginPanel.add(usernameField);
        loginPanel.add(Box.createVerticalStrut(18));

        addLabel(loginPanel, "PASSWORD");
        loginPanel.add(passwordField);
        loginPanel.add(Box.createVerticalStrut(18));

        addLabel(loginPanel, "LOGIN AS");
        loginPanel.add(roleBox);
        loginPanel.add(Box.createVerticalStrut(30));

        loginPanel.add(loginButton);

        rightPanel.add(loginPanel);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);
        setVisible(true);
    }

    private void addLabel(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 11));
        label.setForeground(new Color(155, 180, 210));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(7));
    }

    private void styleField(JTextField field) {
        field.setMaximumSize(new Dimension(270, 38));
        field.setBackground(new Color(35, 52, 76));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 85, 115)),
                new EmptyBorder(5, 10, 5, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void validateLogin() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleBox.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both username and password.");
            return;
        }

        if (role.equals("Admin")
                && username.equals("admin")
                && password.equals("admin123")) {

            JOptionPane.showMessageDialog(this, "Admin login successful!");
            dispose();
            new AdminDashboard();

        } else if (role.equals("Reporter")
                && username.equals("reporter")
                && password.equals("report123")) {

            JOptionPane.showMessageDialog(this, "Reporter login successful!");
            dispose();
            new IncidentReportFrame();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid username, password or role!",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
