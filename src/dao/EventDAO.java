package dao;

import models.Event;
import utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;

public class EventDAO {
    private Connection conn;

    public EventDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public boolean addEvent(Event event) {
        String sql = "INSERT INTO Events (title, description, city, event_date, status, " +
                "max_attendance, venue_id, organizer_id, admin_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, event.getTitle());
            pstmt.setString(2, event.getDescription());
            pstmt.setString(3, event.getCity());
            pstmt.setTimestamp(4, new Timestamp(event.getEventDate().getTime()));
            pstmt.setString(5, event.getStatus());
            pstmt.setInt(6, event.getMaxAttendance());
            pstmt.setInt(7, event.getVenueId());
            pstmt.setInt(8, event.getOrganizerId());

            if (event.getAdminId() > 0) {
                pstmt.setInt(9, event.getAdminId());
            } else {
                pstmt.setNull(9, Types.INTEGER);
            }

            int result = pstmt.executeUpdate();

            if (result > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    event.setEventId(rs.getInt(1));
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error adding event: " + e.getMessage());
        }
        return false;
    }

    public ArrayList<Event> getAllEvents() {
        ArrayList<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM Events ORDER BY event_date DESC";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Event event = new Event(
                        rs.getInt("event_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("city"),
                        rs.getTimestamp("event_date"),
                        rs.getInt("max_attendance")
                );
                event.setStatus(rs.getString("status"));
                event.setVenueId(rs.getInt("venue_id"));
                event.setOrganizerId(rs.getInt("organizer_id"));
                event.setAdminId(rs.getInt("admin_id"));
                events.add(event);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving events: " + e.getMessage());
        }
        return events;
    }

    public Event getEventById(int eventId) {
        String sql = "SELECT * FROM Events WHERE event_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Event event = new Event(
                        rs.getInt("event_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("city"),
                        rs.getTimestamp("event_date"),
                        rs.getInt("max_attendance")
                );
                event.setStatus(rs.getString("status"));
                event.setVenueId(rs.getInt("venue_id"));
                event.setOrganizerId(rs.getInt("organizer_id"));
                event.setAdminId(rs.getInt("admin_id"));
                return event;
            }
        } catch (SQLException e) {
            System.err.println("Error getting event: " + e.getMessage());
        }
        return null;
    }

    public ArrayList<Event> getEventsByOrganizer(int organizerId) {
        ArrayList<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM Events WHERE organizer_id = ? ORDER BY event_date DESC";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, organizerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Event event = new Event(
                        rs.getInt("event_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("city"),
                        rs.getTimestamp("event_date"),
                        rs.getInt("max_attendance")
                );
                event.setStatus(rs.getString("status"));
                event.setVenueId(rs.getInt("venue_id"));
                event.setOrganizerId(rs.getInt("organizer_id"));
                event.setAdminId(rs.getInt("admin_id"));
                events.add(event);
            }
        } catch (SQLException e) {
            System.err.println("Error getting organizer events: " + e.getMessage());
        }
        return events;
    }

    public boolean updateEvent(Event event) {
        String sql = "UPDATE Events SET title=?, description=?, city=?, event_date=?, " +
                "status=?, max_attendance=?, venue_id=? WHERE event_id=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, event.getTitle());
            pstmt.setString(2, event.getDescription());
            pstmt.setString(3, event.getCity());
            pstmt.setTimestamp(4, new Timestamp(event.getEventDate().getTime()));
            pstmt.setString(5, event.getStatus());
            pstmt.setInt(6, event.getMaxAttendance());
            pstmt.setInt(7, event.getVenueId());
            pstmt.setInt(8, event.getEventId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating event: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteEvent(int eventId) {
        String sql = "DELETE FROM Events WHERE event_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting event: " + e.getMessage());
        }
        return false;
    }
}
