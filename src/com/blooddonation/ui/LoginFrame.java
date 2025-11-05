package com.blooddonation.ui;

import com.blooddonation.database.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    // UI Components
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<String> userTypeCombo = new JComboBox<>(new String[]{"DONOR", "HOSPITAL"});

    public LoginFrame() {
        setupUI();
    }

    private void setupUI() {
        setTitle("Blood Donation System - Login");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(4, 2, 18, 18)); // slightly larger gaps
        form.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // Font & component sizing
        Font labelFont = new Font("Arial", Font.BOLD, 18);
        Dimension fieldSize = new Dimension(180, 32);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(labelFont);
        usernameField.setPreferredSize(fieldSize);
        form.add(userLabel);
        form.add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(labelFont);
        passwordField.setPreferredSize(fieldSize);
        form.add(passLabel);
        form.add(passwordField);

        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(labelFont);
        userTypeCombo.setPreferredSize(fieldSize);
        userTypeCombo.setFont(new Font("Arial", Font.BOLD, 18));
        form.add(roleLabel);
        form.add(userTypeCombo);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");
        Font buttonFont = new Font("Arial", Font.BOLD, 20);  // Bigger, bold text
        loginBtn.setFont(buttonFont);
        registerBtn.setFont(buttonFont);
        loginBtn.setPreferredSize(new Dimension(120, 36));          // More compact button
        registerBtn.setPreferredSize(new Dimension(120, 36));

        // After you create these fields
        usernameField.setPreferredSize(fieldSize);
        passwordField.setPreferredSize(fieldSize);

// Add these lines
        Font fieldFont = new Font("Arial", Font.PLAIN, 20);
        usernameField.setFont(fieldFont);
        passwordField.setFont(fieldFont);

// Then add to form as before
        form.add(userLabel);
        form.add(usernameField);
        form.add(passLabel);
        form.add(passwordField);



        loginBtn.addActionListener(e -> handleLogin());
        registerBtn.addActionListener(e -> openRegisterForm());

        // Instead of adding empty labels, add the buttons directly
        form.add(registerBtn);
        form.add(loginBtn);

        setContentPane(form);
    }


    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String userType = userTypeCombo.getSelectedItem().toString();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = "SELECT user_id, username FROM users WHERE username = ? AND password = ? AND user_type = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, userType);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("user_id");
                    JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + username, "Success", JOptionPane.INFORMATION_MESSAGE);

                    // Route by role
                    if ("DONOR".equals(userType)) {
                        new DonorDashboard(userId, username).setVisible(true);
                    } else {
                        new HospitalDashboard(userId, username).setVisible(true);
                    }


                    dispose(); // close login window
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username/password/role!", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void openRegisterForm() {
        // If you already created RegisterFrame, show it; else show a placeholder
        try {
            Class<?> clazz = Class.forName("com.blooddonation.ui.RegisterFrame");
            JFrame rf = (JFrame) clazz.getDeclaredConstructor().newInstance();
            rf.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Registration screen not implemented yet.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
