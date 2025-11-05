package com.blooddonation.ui;

import com.blooddonation.database.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class HospitalDashboard extends JFrame {

    private final int userId;
    private final String username;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Donor Name", "Blood Group", "Age", "City", "Phone"}, 0);
    private JTable table;

    public HospitalDashboard(int userId, String username) {
        this.userId = userId;
        this.username = username;
        setupUI();
        loadDonors();
    }

    private void setupUI() {
        setTitle("Hospital Dashboard");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Get hospital summary for the top
        String summary = getHospitalSummary();

        // -------- TOP PANEL ----------
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(220, 53, 69));
        JLabel lbl = new JLabel(summary, SwingConstants.CENTER);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Arial", Font.BOLD, 24));
        top.add(lbl, BorderLayout.CENTER);

        // -------- TABLE --------------
        table = new JTable(tableModel);
        table.setRowHeight(40);
        Font cellFont = new Font("Arial", Font.PLAIN, 20);
        table.setFont(cellFont);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 22));
        header.setBackground(new Color(220, 53, 69));
        header.setForeground(Color.BLACK);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(180);
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scroll = new JScrollPane(table);

        // -------- SIDEBAR MENU -------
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

        JButton requestBtn = new JButton("Request Blood");
        requestBtn.setFont(new Font("Arial", Font.BOLD, 18));
        requestBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        requestBtn.addActionListener(e -> requestBlood());

        JButton filterBtn = new JButton("Filter Donors");
        filterBtn.setFont(new Font("Arial", Font.BOLD, 18));
        filterBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        filterBtn.addActionListener(e -> filterDonors());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 18));
        refreshBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        refreshBtn.addActionListener(e -> loadDonors());

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 18));
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });

        menuPanel.add(Box.createVerticalStrut(25));
        menuPanel.add(menuButton);
        menuPanel.add(Box.createVerticalStrut(24));
        menuPanel.add(requestBtn);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(filterBtn);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(refreshBtn);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(logoutBtn);
        menuPanel.add(Box.createVerticalGlue());

        // --------- MAIN LAYOUT -------
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        main.add(top, BorderLayout.NORTH);
        main.add(menuPanel, BorderLayout.WEST);
        main.add(scroll, BorderLayout.CENTER);

        setContentPane(main);
    }

    private String getHospitalSummary() {
        String summary = "Hospital User: " + username;
        String sql = "SELECT hospital_name, city FROM hospitals WHERE user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    summary = "Hospital: " + rs.getString("hospital_name") +
                            "   |   City: " + rs.getString("city");
                }
            }
        } catch (SQLException ignored) {}
        return summary;
    }

    private void loadDonors() {
        tableModel.setRowCount(0);
        String sql = "SELECT full_name, blood_group, age, city, phone FROM donors ORDER BY blood_group, full_name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("full_name"),
                        rs.getString("blood_group"),
                        rs.getInt("age"),
                        rs.getString("city"),
                        rs.getString("phone")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Load error: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filterDonors() {
        String[] groups = {"All", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        String selected = (String) JOptionPane.showInputDialog(this, "Select Blood Group:",
                "Filter Donors", JOptionPane.QUESTION_MESSAGE, null, groups, groups[0]);
        if (selected == null) return;

        tableModel.setRowCount(0);
        String sql;
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps;
            if ("All".equals(selected)) {
                sql = "SELECT full_name, blood_group, age, city, phone FROM donors ORDER BY blood_group, full_name";
                ps = conn.prepareStatement(sql);
            } else {
                sql = "SELECT full_name, blood_group, age, city, phone FROM donors WHERE blood_group = ? ORDER BY full_name";
                ps = conn.prepareStatement(sql);
                ps.setString(1, selected);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            rs.getString("full_name"),
                            rs.getString("blood_group"),
                            rs.getInt("age"),
                            rs.getString("city"),
                            rs.getString("phone")
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Filter error: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void requestBlood() {
        int hospitalId = getHospitalId();
        if (hospitalId == -1) {
            JOptionPane.showMessageDialog(this, "Hospital record not found for this login.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String[] groups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        String bg = (String) JOptionPane.showInputDialog(this, "Blood Group Needed:",
                "Request Blood", JOptionPane.QUESTION_MESSAGE, null, groups, groups[0]);
        if (bg == null) return;

        String unitsStr = JOptionPane.showInputDialog(this, "Units needed:", "1");
        if (unitsStr == null) return;
        int units;
        try { units = Integer.parseInt(unitsStr); }
        catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String[] urg = {"Normal", "Urgent", "Critical"};
        String urgency = (String) JOptionPane.showInputDialog(this, "Urgency:",
                "Request Blood", JOptionPane.QUESTION_MESSAGE, null, urg, urg[0]);
        if (urgency == null) return;

        String sql = "INSERT INTO blood_requests (hospital_id, blood_group, units_needed, urgency, request_date) " +
                "VALUES (?, ?, ?, ?, CURDATE())";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hospitalId);
            ps.setString(2, bg);
            ps.setInt(3, units);
            ps.setString(4, urgency);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Request posted.\nBlood Group: " + bg +
                    "\nUnits: " + units + "\nUrgency: " + urgency, "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Insert error: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getHospitalId() {
        String sql = "SELECT hospital_id FROM hospitals WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt("hospital_id");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return -1;
    }
}
