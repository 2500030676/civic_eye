package civiceye.util;

import civiceye.model.Deployment;
import java.sql.*;

public class DeploymentDAO {

    public void insert(Deployment d) throws Exception {
        String sql = "INSERT INTO deployments (team_id, start_time, end_time, sector) VALUES (?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.teamId);
            ps.setInt(2, d.start);
            ps.setInt(3, d.end);
            ps.setString(4, d.sector);
            ps.executeUpdate();
            System.out.println("Deployment inserted!");
        }
    }

    public void getAll() throws Exception {
        String sql = "SELECT * FROM deployments";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println(rs.getString("team_id") + " | " +
                    rs.getString("sector") + " | " +
                    rs.getInt("start_time") + " | " +
                    rs.getInt("end_time"));
            }
        }
    }

    public void updateSector(String teamId, String sector) throws Exception {
        String sql = "UPDATE deployments SET sector=? WHERE team_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sector);
            ps.setString(2, teamId);
            ps.executeUpdate();
            System.out.println("Deployment updated!");
        }
    }

    public void delete(String teamId) throws Exception {
        String sql = "DELETE FROM deployments WHERE team_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teamId);
            ps.executeUpdate();
            System.out.println("Deployment deleted!");
        }
    }
}