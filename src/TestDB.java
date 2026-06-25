import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestDB {
    public static void main(String[] args) {
        try {
            // Load PostgreSQL driver
            Class.forName("org.postgresql.Driver");

            // Connection details (use your pgAdmin values)
          String url = "jdbc:postgresql://localhost:2021/civic_eye";
            String user = "postgres";
            String password = "root";

            // Connect
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connected!");

            // Test query
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT version();");
            if (rs.next()) {
                System.out.println("PostgreSQL version: " + rs.getString(1));
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
