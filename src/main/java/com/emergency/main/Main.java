package com.emergency.main;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import com.emergency.gui.LoginFrame;
import com.emergency.database.DatabaseConnection;

public class Main {

    public static void main(String[] args) {

        DatabaseConnection.initializeDatabase();

        SwingUtilities.invokeLater(() -> {
            new LoginFrame();
        });
    }
}
