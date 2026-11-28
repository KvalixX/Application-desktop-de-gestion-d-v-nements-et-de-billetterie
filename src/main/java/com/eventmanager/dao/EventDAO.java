package com.eventmanager.dao;

import com.eventmanager.database.DatabaseConnection;
import com.eventmanager.model.Event;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion CRUD des événements dans MySQL.
 */
public class EventDAO {

    private static final String BASE_SELECT =
            "SELECT e.*, c.name AS category_name, s.name AS salle_name "
            + "FROM events e "
            + "LEFT JOIN categories c ON e.category_id = c.id "
            + "LEFT JOIN salles s ON e.salle_id = s.id ";

    private Event mapRow(ResultSet rs) throws SQLException {
        Event event = new Event(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("date"),
                rs.getString("time"),
                rs.getDouble("price"),
                rs.getInt("available_seats"),
                rs.getString("image"),
                rs.getInt("category_id"),
                rs.getInt("salle_id"),
                rs.getString("status")
        );
        event.setCategoryName(rs.getString("category_name"));
        event.setSalleName(rs.getString("salle_name"));
        return event;
    }

    public List<Event> getAllEvents() {
        List<Event> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY e.date ASC, e.time ASC";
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

    public Event getEventById(int id) {
        String sql = BASE_SELECT + "WHERE e.id = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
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

    public List<Event> searchEvents(String keyword, int categoryId) {
        List<Event> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1 ");
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (e.title LIKE ? OR e.description LIKE ? OR s.name LIKE ?) ");
        }
        if (categoryId > 0) {
            sql.append("AND e.category_id = ? ");
        }
        sql.append("ORDER BY e.date ASC, e.time ASC");

        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                int idx = 1;
                if (keyword != null && !keyword.trim().isEmpty()) {
                    String pattern = "%" + keyword.trim() + "%";
                    ps.setString(idx++, pattern);
                    ps.setString(idx++, pattern);
                    ps.setString(idx++, pattern);
                }
                if (categoryId > 0) {
                    ps.setInt(idx, categoryId);
                }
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

    public List<Event> getEventsByDate(String date) {
        List<Event> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE e.date = ? ORDER BY e.time ASC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, date);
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

    public List<Event> getEventsBetweenDates(String startDate, String endDate) {
        List<Event> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE e.date BETWEEN ? AND ? ORDER BY e.date ASC, e.time ASC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, startDate);
                ps.setString(2, endDate);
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

    public int addEvent(Event event) throws SQLException {
        String sql = "INSERT INTO events (title, description, date, time, price, available_seats, image, category_id, salle_id, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, event.getTitle());
            ps.setString(2, event.getDescription());
            ps.setString(3, event.getDate());
            ps.setString(4, event.getTime());
            ps.setDouble(5, event.getPrice());
            ps.setInt(6, event.getAvailableSeats());
            ps.setString(7, event.getImage() != null ? event.getImage() : "default_event.png");
            ps.setInt(8, event.getCategoryId());
            ps.setInt(9, event.getSalleId());
            ps.setString(10, event.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public void updateEvent(Event event) throws SQLException {
        String sql = "UPDATE events SET title = ?, description = ?, date = ?, time = ?, price = ?, "
                + "available_seats = ?, image = ?, category_id = ?, salle_id = ?, status = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, event.getTitle());
            ps.setString(2, event.getDescription());
            ps.setString(3, event.getDate());
            ps.setString(4, event.getTime());
            ps.setDouble(5, event.getPrice());
            ps.setInt(6, event.getAvailableSeats());
            ps.setString(7, event.getImage() != null ? event.getImage() : "default_event.png");
            ps.setInt(8, event.getCategoryId());
            ps.setInt(9, event.getSalleId());
            ps.setString(10, event.getStatus());
            ps.setInt(11, event.getId());
            ps.executeUpdate();
        }
    }

    public void deleteEvent(int id) throws SQLException {
        String sql = "DELETE FROM events WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int countEvents() {
        String sql = "SELECT COUNT(*) FROM events";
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
}
