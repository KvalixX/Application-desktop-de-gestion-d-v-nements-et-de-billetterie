package com.eventmanager.dao;

import com.eventmanager.database.DatabaseConnection;
import com.eventmanager.model.Ticket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des billets (Standard, VIP, Premium).
 */
public class TicketDAO {

    private Ticket mapRow(ResultSet rs) throws SQLException {
        Ticket ticket = new Ticket(
                rs.getInt("id"),
                rs.getInt("event_id"),
                rs.getString("ticket_type"),
                rs.getDouble("price"),
                rs.getInt("quantity")
        );
        ticket.setEventTitle(rs.getString("event_title"));
        ticket.setSoldQuantity(rs.getInt("sold_qty"));
        return ticket;
    }

    public List<Ticket> getAllTickets() {
        List<Ticket> list = new ArrayList<>();
        String sql = "SELECT t.*, e.title AS event_title, "
                + "COALESCE((SELECT SUM(r.quantity) FROM reservations r WHERE r.ticket_id = t.id AND r.status != 'Annulée'), 0) AS sold_qty "
                + "FROM tickets t JOIN events e ON t.event_id = e.id ORDER BY e.date ASC, t.price ASC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Ticket> getTicketsByEventId(int eventId) {
        List<Ticket> list = new ArrayList<>();
        String sql = "SELECT t.*, e.title AS event_title, "
                + "COALESCE((SELECT SUM(r.quantity) FROM reservations r WHERE r.ticket_id = t.id AND r.status != 'Annulée'), 0) AS sold_qty "
                + "FROM tickets t JOIN events e ON t.event_id = e.id WHERE t.event_id = ? ORDER BY t.price ASC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void addTicket(Ticket ticket) throws SQLException {
        String sql = "INSERT INTO tickets (event_id, ticket_type, price, quantity) VALUES (?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticket.getEventId());
            ps.setString(2, ticket.getTicketType());
            ps.setDouble(3, ticket.getPrice());
            ps.setInt(4, ticket.getQuantity());
            ps.executeUpdate();
        }
    }

    public void updateTicket(Ticket ticket) throws SQLException {
        String sql = "UPDATE tickets SET event_id = ?, ticket_type = ?, price = ?, quantity = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticket.getEventId());
            ps.setString(2, ticket.getTicketType());
            ps.setDouble(3, ticket.getPrice());
            ps.setInt(4, ticket.getQuantity());
            ps.setInt(5, ticket.getId());
            ps.executeUpdate();
        }
    }

    public void deleteTicket(int id) throws SQLException {
        String sql = "DELETE FROM tickets WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
