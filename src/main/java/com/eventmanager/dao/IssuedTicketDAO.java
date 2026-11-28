package com.eventmanager.dao;

import com.eventmanager.database.DatabaseConnection;
import com.eventmanager.model.IssuedTicket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des billets émis avec QR Code et le contrôle d'accès à l'entrée.
 */
public class IssuedTicketDAO {

    private static final String BASE_SELECT =
            "SELECT it.*, e.title AS event_title, e.date AS event_date, e.time AS event_time, "
            + "s.name AS salle_name, t.ticket_type, t.price "
            + "FROM issued_tickets it "
            + "JOIN reservations r ON it.reservation_id = r.id "
            + "JOIN events e ON r.event_id = e.id "
            + "JOIN salles s ON e.salle_id = s.id "
            + "JOIN tickets t ON r.ticket_id = t.id ";

    private IssuedTicket mapRow(ResultSet rs) throws SQLException {
        IssuedTicket it = new IssuedTicket(
                rs.getInt("id"),
                rs.getInt("reservation_id"),
                rs.getString("ticket_code"),
                rs.getString("holder_name"),
                rs.getString("status"),
                rs.getString("used_at")
        );
        it.setEventTitle(rs.getString("event_title"));
        it.setEventDate(rs.getString("event_date"));
        it.setEventTime(rs.getString("event_time"));
        it.setSalleName(rs.getString("salle_name"));
        it.setTicketType(rs.getString("ticket_type"));
        it.setPrice(rs.getDouble("price"));
        return it;
    }

    public List<IssuedTicket> getTicketsByReservationId(int resId) {
        List<IssuedTicket> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE it.reservation_id = ? ORDER BY it.id ASC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, resId);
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

    public List<IssuedTicket> getTicketsByClientEmail(String email) {
        List<IssuedTicket> list = new ArrayList<>();
        String sql = BASE_SELECT + "JOIN clients c ON r.client_id = c.id WHERE c.email = ? ORDER BY it.id DESC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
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

    public IssuedTicket getTicketByCode(String code) {
        String sql = BASE_SELECT + "WHERE it.ticket_code = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, code != null ? code.trim() : "");
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Contrôle d'accès : valide le billet à l'entrée et le passe au statut USED (Section 4.10).
     */
    public String checkInTicket(String code) throws SQLException {
        IssuedTicket ticket = getTicketByCode(code);
        if (ticket == null) {
            return "BILLET_INTROUVABLE";
        }
        if ("USED".equalsIgnoreCase(ticket.getStatus())) {
            return "DEJA_UTILISE";
        }
        if ("CANCELLED".equalsIgnoreCase(ticket.getStatus())) {
            return "ANNULE";
        }

        String sql = "UPDATE issued_tickets SET status = 'USED', used_at = CURRENT_TIMESTAMP WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticket.getId());
            ps.executeUpdate();
        }
        return "VALIDE";
    }

    public void addIssuedTicket(IssuedTicket ticket) throws SQLException {
        String sql = "INSERT INTO issued_tickets (reservation_id, ticket_code, holder_name, status) VALUES (?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticket.getReservationId());
            ps.setString(2, ticket.getTicketCode());
            ps.setString(3, ticket.getHolderName());
            ps.setString(4, ticket.getStatus());
            ps.executeUpdate();
        }
    }
}
