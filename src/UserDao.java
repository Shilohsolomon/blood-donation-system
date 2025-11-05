import java.sql.*;

public class UserDao {
    private static final String URL  = "jdbc:mysql://localhost:3306/blood_donation_db?serverTimezone=UTC";
    private static final String USER = "root";    // or bd_user
    private static final String PASS = "shiloh";  // your password

    public boolean login(String username, String password, String userType) {
        String sql = "SELECT 1 FROM users WHERE username=? AND password=? AND user_type=?";
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, userType);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
