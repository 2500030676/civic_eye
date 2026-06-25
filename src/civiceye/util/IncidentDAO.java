package civiceye.util;

import civiceye.model.Incident;
import java.sql.*;

public class IncidentDAO {

    public void insert(Incident i) throws Exception {
        String sql = "INSERT INTO incidents (sector, description, status, severity, timestamp, location, assigned_to) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, i.sector);
            ps.setString(2, i.description);
            ps.setString(3, i.status);
            ps.setInt(4, i.severity);
            ps.setLong(5, i.timestamp);
            ps.setString(6, i.location);
            ps.setString(7, i.assignedTo);
            ps.executeUpdate();
            System.out.println("Incident inserted!");
        }
    }

    public void getAll() throws Exception {
        String sql = "SELECT * FROM incidents";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " +
                    rs.getString("sector") + " | " +
                    rs.getString("description") + " | " +
                    rs.getString("status") + " | " +
                    rs.getInt("severity") + " | " +
                    rs.getString("assigned_to"));
            }
        }
    }

    public void updateStatus(int id, String status) throws Exception {
        String sql = "UPDATE incidents SET status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
            System.out.println("Incident updated!");
        }
    }

    public void delete(int id) throws Exception {
        String sql = "DELETE FROM incidents WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("Incident deleted!");
        }
    }
}