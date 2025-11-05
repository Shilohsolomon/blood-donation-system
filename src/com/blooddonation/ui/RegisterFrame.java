package com.blooddonation.ui;

import com.blooddonation.database.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterFrame extends JFrame {

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JTextField fullNameField = new JTextField();
    private final JComboBox<String> bloodGroupCombo =
            new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
    private final JTextField ageField = new JTextField();
    private final JTextField cityField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField emailField = new JTextField();

    public RegisterFrame() {
        setupUI();
    }

    private void setupUI() {
        setTitle("Donor Registration");
        setSize(420, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(9, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        form.add(new JLabel("Username:"));
        form.add(usernameField);

        form.add(new JLabel("Password:"));
        form.add(passwordField);

        form.add(new JLabel("Full Name:"));
        form.add(fullNameField);

        form.add(new JLabel("Blood Group:"));
        form.add(bloodGroupCombo);

        form.add(new JLabel("Age:"));
        form.add(ageField);

        form.add(new JLabel("City:"));
        form.add(cityField);

        form.add(new JLabel("Phone:"));
        form.add(phoneField);

        form.add(new JLabel("Email:"));
        form.add(emailField);

        JButton registerBtn = new JButton("Register");
        registerBtn.addActionListener(e -> handleRegister());
        form.add(new JLabel());
        form.add(registerBtn);

        setContentPane(form);
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String fullName = fullNameField.getText().trim();
        String bloodGroup = (String) bloodGroupCombo.getSelectedItem();
        String ageStr = ageField.getText().trim();
        String city = cityField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        // Basic validation
        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || ageStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields (username, password, full name, age).",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age < 18 || age > 65) {
                JOptionPane.showMessageDialog(this, "Age must be between 18 and 65.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric age.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Insert both rows in one transaction
        String insertUser = "INSERT INTO users (username, password, user_type, email, phone) VALUES (?, ?, 'DONOR', ?, ?)";
        String insertDonor = "INSERT INTO donors (user_id, full_name, blood_group, age, city, phone) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection is null. Check DatabaseConnection config.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            conn.setAutoCommit(false);

            // Prevent duplicate usernames
            try (PreparedStatement check = conn.prepareStatement("SELECT 1 FROM users WHERE username = ?")) {
                check.setString(1, username);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Username already exists. Please choose another.",
                                "Validation", JOptionPane.WARNING_MESSAGE);
                        conn.setAutoCommit(true);
                        return;
                    }
                }
            }

            int newUserId = -1;
            try (PreparedStatement psUser = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, username);
                psUser.setString(2, password); // plain for beginners; later replace with BCrypt
                psUser.setString(3, email);
                psUser.setString(4, phone);
                psUser.executeUpdate();

                try (ResultSet keys = psUser.getGeneratedKeys()) {
                    if (keys.next()) newUserId = keys.getInt(1);
                }
            }

            if (newUserId <= 0) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Could not create user record.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (PreparedStatement psDonor = conn.prepareStatement(insertDonor)) {
                psDonor.setInt(1, newUserId);
                psDonor.setString(2, fullName);
                psDonor.setString(3, bloodGroup);
                psDonor.setInt(4, age);
                psDonor.setString(5, city);
                psDonor.setString(6, phone);
                psDonor.executeUpdate();
            }

            conn.commit();
            conn.setAutoCommit(true);

            JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new RegisterFrame().setVisible(true));
    }
}
