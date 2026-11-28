package com.eventmanager.dao;

import com.eventmanager.database.DatabaseConnection;
import com.eventmanager.model.Categorie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des catégories d'événements.
 */
public class CategorieDAO {

    public List<Categorie> getAllCategories() {
        List<Categorie> list = new ArrayList<>();
        String sql = "SELECT id, name, description FROM categories ORDER BY name";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Categorie(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("description")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void addCategorie(Categorie categorie) throws SQLException {
        String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categorie.getName());
            ps.setString(2, categorie.getDescription());
            ps.executeUpdate();
        }
    }

    public void updateCategorie(Categorie categorie) throws SQLException {
        String sql = "UPDATE categories SET name = ?, description = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categorie.getName());
            ps.setString(2, categorie.getDescription());
            ps.setInt(3, categorie.getId());
            ps.executeUpdate();
        }
    }

    public void deleteCategorie(int id) throws SQLException {
        String sql = "DELETE FROM categories WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
