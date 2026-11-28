package com.eventmanager.dao;

import com.eventmanager.database.DatabaseConnection;
import com.eventmanager.model.User;
import com.eventmanager.utils.PasswordUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO pour la gestion de l'authentification et des utilisateurs (inscription, login, vérification).
 */
public class UserDAO {

    /**
     * Vérifie les identifiants dans MySQL et retourne l'utilisateur si valide (supporte mot de passe haché ou démo).
     */
    public User authenticate(String email, String password) throws SQLException {
        String sql = "SELECT id, name, email, password, role FROM users WHERE email = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedPwd = rs.getString("password");
                    if (PasswordUtils.verifyPassword(password, storedPwd)) {
                        return new User(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("email"),
                                storedPwd,
                                rs.getString("role")
                        );
                    }
                }
            }
        }
        return null;
    }

    /**
     * Vérifie si un email existe déjà dans la base.
     */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT id FROM users WHERE email = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Inscription d'un nouveau client (Section 4.1 du Cahier des Charges).
     */
    public boolean registerClient(String name, String email, String password, String phone) throws SQLException {
        if (emailExists(email)) {
            return false;
        }

        String hashedPassword = PasswordUtils.hashPassword(password);
        Connection conn = DatabaseConnection.getConnection();

        // 1. Inscription dans la table users
        String sqlUser = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, 'CLIENT')";
        try (PreparedStatement ps = conn.prepareStatement(sqlUser)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hashedPassword);
            ps.executeUpdate();
        }

        // 2. Création de la fiche correspondante dans la table clients
        String sqlClient = "INSERT INTO clients (name, email, phone) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE name = VALUES(name), phone = VALUES(phone)";
        try (PreparedStatement ps = conn.prepareStatement(sqlClient)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone != null && !phone.isEmpty() ? phone : "0600-000000");
            ps.executeUpdate();
        }

        return true;
    }

    /**
     * Met à jour le mot de passe d'un utilisateur en SHA-256.
     */
    public boolean updatePassword(int userId, String newPassword) throws SQLException {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtils.hashPassword(newPassword));
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }
}
