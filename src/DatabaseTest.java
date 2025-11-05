import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseTest {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/blood_donation_db?serverTimezone=UTC";
        String user = "root";               // change to your MySQL user
        String pass = "shiloh";      // change to your MySQL password

        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            System.out.println("Connected: " + c.isValid(2));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

