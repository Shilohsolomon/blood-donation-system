package com.blooddonation.ui;

import com.blooddonation.database.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class DonorDashboard extends JFrame {

    private final int userId;
    private final String username;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Hospital Name", "Blood Group", "Units Needed", "Urgency", "City"}, 0);
    private JTable table;

    public DonorDashboard(int userId, String username) {
        this.userId = userId;
        this.username = username;
        setupUI();
        loadBloodRequests();
    }

    private void setupUI() {
        setTitle("Donor Dashboard");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Get donor details for summary
        String donorSummary = getDonorSummary();

        // ------- Top Panel (Donor details) -------
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(220, 53, 69));
        JLabel info = new JLabel(donorSummary, SwingConstants.CENTER);
        info.setForeground(Color.WHITE);
        info.setFont(new Font("Arial", Font.BOLD, 24));
        top.add(info, BorderLayout.CENTER);

        // ------------ Table Setup ---------------
        table = new JTable(tableModel);
        table.setRowHeight(40); // Larger rows
        Font cellFont = new Font("Arial", Font.PLAIN, 20);
        table.setFont(cellFont);

        // Table header style
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 22));
        header.setBackground(new Color(220, 53, 69));
        header.setForeground(Color.BLACK);

        // Center all columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(180);
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scroll = new JScrollPane(table);

        // ------- Sidebar "Menu" -------
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(new Color(245, 245, 245));
        menuPanel.setPreferredSize(new Dimension(170, this.getHeight()));

        JButton menuButton = new JButton("\u2630"); // ☰
        menuButton.setFont(new Font("SansSerif", Font.BOLD, 36));
        menuButton.setFocusPainted(false);
        menuButton.setContentAreaFilled(false);
        menuButton.setBorderPainted(false);
        menuButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton refresh = new JButton("Refresh");
        refresh.setAlignmentX(Component.CENTER_ALIGNMENT);
        refresh.setFont(new Font("Arial", Font.BOLD, 18));
        refresh.addActionListener(e -> loadBloodRequests());

        JButton myInfo = new JButton("My Info");
        myInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        myInfo.setFont(new Font("Arial", Font.BOLD, 18));
        myInfo.addActionListener(e -> showMyInfo());

        JButton logout = new JButton("Logout");
        logout.setAlignmentX(Component.CENTER_ALIGNMENT);
        logout.setFont(new Font("Arial", Font.BOLD, 18));
        logout.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });

        menuPanel.add(Box.createVerticalStrut(25));
        menuPanel.add(menuButton);
        menuPanel.add(Box.createVerticalStrut(24));
        menuPanel.add(refresh);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(myInfo);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(logout);
        menuPanel.add(Box.createVerticalGlue());

        // ------- Main Layout -------
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        main.add(top, BorderLayout.NORTH);
        main.add(menuPanel, BorderLayout.WEST);
        main.add(scroll, BorderLayout.CENTER);

        setContentPane(main);
    }

    private String getDonorSummary() {
        String summary = "Donor: " + username;
        String sql = "SELECT full_name, blood_group, city FROM donors WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    summary = "Donor: " + rs.getString("full_name") +
                            "   |   Blood Group: " + rs.getString("blood_group") +
                            "   |   City: " + rs.getString("city");
                }
            }
        } catch (SQLException ignored) {}
        return summary;
    }

    private void loadBloodRequests() {
        tableModel.setRowCount(0);
        String sql = "SELECT h.hospital_name, br.blood_group, br.units_needed, br.urgency, h.city " +
                "FROM blood_requests br JOIN hospitals h ON br.hospital_id = h.hospital_id " +
                "ORDER BY br.request_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("hospital_name"),
                        rs.getString("blood_group"),
                        rs.getInt("units_needed"),
                        rs.getString("urgency"),
                        rs.getString("city")
                });
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No blood requests right now.", "Info",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Load error: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showMyInfo() {
        String sql = "SELECT d.full_name, d.blood_group, d.age, d.city, d.phone, u.email " +
                "FROM donors d JOIN users u ON d.user_id = u.user_id WHERE d.user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String info = "Name: " + rs.getString("full_name") + "\n" +
                            "Blood Group: " + rs.getString("blood_group") + "\n" +
                            "Age: " + rs.getInt("age") + "\n" +
                            "City: " + rs.getString("city") + "\n" +
                            "Phone: " + rs.getString("phone") + "\n" +
                            "Email: " + rs.getString("email");
                    JOptionPane.showMessageDialog(this, info, "My Info", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "No donor profile found. Register first.",
                            "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Info load error: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
