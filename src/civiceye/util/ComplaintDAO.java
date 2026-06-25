package civiceye.util;

import civiceye.model.Complaint;
import java.sql.*;

public class ComplaintDAO {

    // CREATE
    public void insert(Complaint c) throws Exception {
        String sql = "INSERT INTO complaints (citizen_id, sector, description, status, priority, filed_at, location) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.citizenId);
            ps.setString(2, c.sector);
            ps.setString(3, c.description);
            ps.setString(4, c.status);
            ps.setInt(5, c.priority);
            ps.setLong(6, c.filedAt);
            ps.setString(7, c.location);
            ps.executeUpdate();
            System.out.println("Complaint inserted!");
        }
    }

    // READ ALL
    public void getAll() throws Exception {
        String sql = "SELECT * FROM complaints";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println(rs.getInt("complaint_id") + " | " +
                    rs.getString("citizen_id") + " | " +
                    rs.getString("sector") + " | " +
                    rs.getString("status") + " | " +
                    rs.getInt("priority"));
            }
        }
    }

    // UPDATE
    public void updateStatus(int id, String status) throws Exception {
        String sql = "UPDATE complaints SET status=? WHERE complaint_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
            System.out.println("Complaint updated!");
        }
    }

    // DELETE
    public void delete(int id) throws Exception {
        String sql = "DELETE FROM complaints WHERE complaint_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("Complaint deleted!");
        }
    }
}