package civiceye.util;

import civiceye.model.RepairTask;
import java.sql.*;

public class RepairTaskDAO {

    public void insert(RepairTask r) throws Exception {
        String sql = "INSERT INTO repair_tasks (name, cost, value) VALUES (?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.name);
            ps.setInt(2, r.cost);
            ps.setInt(3, r.value);
            ps.executeUpdate();
            System.out.println("RepairTask inserted!");
        }
    }

    public void getAll() throws Exception {
        String sql = "SELECT * FROM repair_tasks";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " +
                    rs.getString("name") + " | " +
                    rs.getInt("cost") + " | " +
                    rs.getInt("value"));
            }
        }
    }

    public void update(int id, int cost, int value) throws Exception {
        String sql = "UPDATE repair_tasks SET cost=?, value=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cost);
            ps.setInt(2, value);
            ps.setInt(3, id);
            ps.executeUpdate();
            System.out.println("RepairTask updated!");
        }
    }

    public void delete(int id) throws Exception {
        String sql = "DELETE FROM repair_tasks WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("RepairTask deleted!");
        }
    }
}