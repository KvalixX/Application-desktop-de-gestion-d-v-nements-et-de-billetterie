package com.eventmanager.dao;

import com.eventmanager.database.DatabaseConnection;
import com.eventmanager.model.Salle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des salles.
 */
public class SalleDAO {

    public List<Salle> getAllSalles() {
        List<Salle> list = new ArrayList<>();
        String sql = "SELECT s.id, s.name, s.location, s.capacity, COUNT(e.id) AS event_count "
                + "FROM salles s LEFT JOIN events e ON s.id = e.salle_id "
                + "GROUP BY s.id, s.name, s.location, s.capacity ORDER BY s.id";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Salle salle = new Salle(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("location"),
                            rs.getInt("capacity")
                    );
                    salle.setEventCount(rs.getInt("event_count"));
                    list.add(salle);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Salle getSalleById(int id) {
        String sql = "SELECT id, name, location, capacity FROM salles WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Salle(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("location"),
                                rs.getInt("capacity")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void addSalle(Salle salle) throws SQLException {
        String sql = "INSERT INTO salles (name, location, capacity) VALUES (?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, salle.getName());
            ps.setString(2, salle.getLocation());
            ps.setInt(3, salle.getCapacity());
            ps.executeUpdate();
        }
    }

    public void updateSalle(Salle salle) throws SQLException {
        String sql = "UPDATE salles SET name = ?, location = ?, capacity = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, salle.getName());
            ps.setString(2, salle.getLocation());
            ps.setInt(3, salle.getCapacity());
            ps.setInt(4, salle.getId());
            ps.executeUpdate();
        }
    }

    public void deleteSalle(int id) throws SQLException {
        String sql = "DELETE FROM salles WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
