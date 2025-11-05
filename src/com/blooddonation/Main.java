package com.blooddonation;

import com.blooddonation.database.DatabaseConnection;
import com.blooddonation.ui.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        // Quick DB connectivity check
        System.out.println("Testing database connection...");
        if (!DatabaseConnection.testConnection()) {
            System.err.println("Failed to connect to database!");
            System.err.println("Check:");
            System.err.println("1) MySQL is running");
            System.err.println("2) Schema 'blood_donation_db' exists");
            System.err.println("3) DatabaseConnection URL/user/password are correct");
            return;
        }

        // Use system l ok & feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Start the app with the login screen
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
