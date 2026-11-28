package com.eventmanager.dao;

import com.eventmanager.database.DatabaseConnection;
import com.eventmanager.model.Reservation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO pour la gestion des réservations, des paiements et des statistiques globales.
 */
public class ReservationDAO {

    private static final String BASE_SELECT =
            "SELECT r.*, c.name AS client_name, e.title AS event_title, t.ticket_type "
            + "FROM reservations r "
            + "JOIN clients c ON r.client_id = c.id "
            + "JOIN events e ON r.event_id = e.id "
            + "JOIN tickets t ON r.ticket_id = t.id ";

    private Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation res = new Reservation(
                rs.getInt("id"),
                rs.getInt("client_id"),
                rs.getInt("event_id"),
                rs.getInt("ticket_id"),
                rs.getInt("quantity"),
                rs.getDouble("total_price"),
                rs.getString("reservation_date"),
                rs.getString("status")
        );
        res.setClientName(rs.getString("client_name"));
        res.setEventTitle(rs.getString("event_title"));
        res.setTicketType(rs.getString("ticket_type"));
        return res;
    }

    public List<Reservation> getAllReservations() {
        List<Reservation> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY r.reservation_date DESC";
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

    public List<Reservation> getReservationsByEventId(int eventId) {
        List<Reservation> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE r.event_id = ? ORDER BY r.reservation_date DESC";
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

    public List<Reservation> getReservationsByClientId(int clientId) {
        List<Reservation> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE r.client_id = ? ORDER BY r.reservation_date DESC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, clientId);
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

    /**
     * Crée une réservation avec paiement simulé et génération automatique des billets avec QR Code.
     * Retourne l'identifiant de la réservation créée.
     */
    public int createReservationWithPayment(Reservation res, String paymentMethod, String clientName) throws SQLException {
        String insertSql = "INSERT INTO reservations (client_id, event_id, ticket_id, quantity, total_price, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String updateTicketSql = "UPDATE tickets SET quantity = GREATEST(0, quantity - ?) WHERE id = ?";
        String updateEventSql = "UPDATE events SET available_seats = GREATEST(0, available_seats - ?) WHERE id = ?";
        String insertPaymentSql = "INSERT INTO payments (reservation_id, payment_method, amount, status, transaction_ref) "
                + "VALUES (?, ?, ?, 'PAID', ?)";
        String insertIssuedSql = "INSERT INTO issued_tickets (reservation_id, ticket_code, holder_name, status) "
                + "VALUES (?, ?, ?, 'VALID')";

        Connection conn = DatabaseConnection.getConnection();
        int generatedResId = -1;

        try (PreparedStatement psInsert = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            psInsert.setInt(1, res.getClientId());
            psInsert.setInt(2, res.getEventId());
            psInsert.setInt(3, res.getTicketId());
            psInsert.setInt(4, res.getQuantity());
            psInsert.setDouble(5, res.getTotalPrice());
            psInsert.setString(6, res.getStatus());
            psInsert.executeUpdate();

            try (ResultSet keys = psInsert.getGeneratedKeys()) {
                if (keys.next()) {
                    generatedResId = keys.getInt(1);
                }
            }
        }

        if (generatedResId > 0) {
            // 1. Décrémenter stocks
            try (PreparedStatement psT = conn.prepareStatement(updateTicketSql)) {
                psT.setInt(1, res.getQuantity());
                psT.setInt(2, res.getTicketId());
                psT.executeUpdate();
            }
            try (PreparedStatement psE = conn.prepareStatement(updateEventSql)) {
                psE.setInt(1, res.getQuantity());
                psE.setInt(2, res.getEventId());
                psE.executeUpdate();
            }

            // 2. Enregistrer le paiement simulé
            String txnRef = "TXN-" + System.currentTimeMillis() + "-" + generatedResId;
            try (PreparedStatement psPay = conn.prepareStatement(insertPaymentSql)) {
                psPay.setInt(1, generatedResId);
                psPay.setString(2, paymentMethod != null ? paymentMethod : "CARTE_BANCAIRE");
                psPay.setDouble(3, res.getTotalPrice());
                psPay.setString(4, txnRef);
                psPay.executeUpdate();
            }

            // 3. Générer les billets nominatifs uniques avec code QR
            for (int i = 1; i <= res.getQuantity(); i++) {
                String code = String.format("TCK-%d-%04d-%c",
                        java.time.LocalDate.now().getYear(),
                        generatedResId,
                        (char) ('A' + (i - 1)));
                String holder = clientName + (res.getQuantity() > 1 ? " (Billet " + i + ")" : "");
                try (PreparedStatement psIss = conn.prepareStatement(insertIssuedSql)) {
                    psIss.setInt(1, generatedResId);
                    psIss.setString(2, code);
                    psIss.setString(3, holder);
                    psIss.executeUpdate();
                }
            }
        }

        return generatedResId;
    }

    public void addReservation(Reservation res) throws SQLException {
        createReservationWithPayment(res, "CARTE_BANCAIRE", "Client");
    }

    public void updateReservationStatus(int reservationId, String newStatus) throws SQLException {
        String sql = "UPDATE reservations SET status = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, reservationId);
            ps.executeUpdate();
        }
        if ("Annulée".equalsIgnoreCase(newStatus)) {
            String cancelTickets = "UPDATE issued_tickets SET status = 'CANCELLED' WHERE reservation_id = ?";
            try (PreparedStatement psC = conn.prepareStatement(cancelTickets)) {
                psC.setInt(1, reservationId);
                psC.executeUpdate();
            }
        }
    }

    public void deleteReservation(int id) throws SQLException {
        String sql = "DELETE FROM reservations WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int countReservations() {
        String sql = "SELECT COUNT(*) FROM reservations";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countTicketsSold() {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM reservations WHERE status != 'Annulée'";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double getTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(total_price), 0) FROM reservations WHERE status = 'Confirmée'";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public String getMostPopularEvent() {
        String sql = "SELECT e.title, SUM(r.quantity) AS total "
                + "FROM reservations r JOIN events e ON r.event_id = e.id "
                + "WHERE r.status != 'Annulée' GROUP BY e.id, e.title ORDER BY total DESC LIMIT 1";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("title") + " (" + rs.getInt("total") + " billets)";
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Aucune donnée";
    }

    public String getMostPopularCategory() {
        String sql = "SELECT c.name, SUM(r.quantity) AS total "
                + "FROM reservations r JOIN events e ON r.event_id = e.id "
                + "JOIN categories c ON e.category_id = c.id "
                + "WHERE r.status != 'Annulée' GROUP BY c.id, c.name ORDER BY total DESC LIMIT 1";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Aucune donnée";
    }

    public Map<String, Double> getRevenueByCategory() {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = "SELECT c.name, COALESCE(SUM(r.total_price), 0) AS revenue "
                + "FROM categories c "
                + "LEFT JOIN events e ON e.category_id = c.id "
                + "LEFT JOIN reservations r ON r.event_id = e.id AND r.status = 'Confirmée' "
                + "GROUP BY c.id, c.name ORDER BY revenue DESC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("name"), rs.getDouble("revenue"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public Map<String, Integer> getTicketsSoldByEvent() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT e.title, COALESCE(SUM(r.quantity), 0) AS qty "
                + "FROM events e LEFT JOIN reservations r ON r.event_id = e.id AND r.status != 'Annulée' "
                + "GROUP BY e.id, e.title ORDER BY qty DESC LIMIT 6";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("title"), rs.getInt("qty"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    /**
     * Recommandation intelligente : identifie la catégorie la plus réservée par le client (Section 4.13).
     */
    public int getFavoriteCategoryId(int clientId) {
        String sql = "SELECT e.category_id, COUNT(*) AS cnt "
                + "FROM reservations r JOIN events e ON r.event_id = e.id "
                + "WHERE r.client_id = ? AND r.status != 'Annulée' "
                + "GROUP BY e.category_id ORDER BY cnt DESC LIMIT 1";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, clientId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return rs.getInt("category_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
