package dao;

import models.Ticket;
import utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;

public class TicketDAO {
    private Connection conn;

    public TicketDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public boolean addTicket(Ticket ticket) {
        String sql = "INSERT INTO Tickets (event_id, ticket_type, price, available_quantity) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, ticket.getEventId());
            pstmt.setString(2, ticket.getTicketType());
            pstmt.setDouble(3, ticket.getPrice());
            pstmt.setInt(4, ticket.getAvailableQuantity());

            int result = pstmt.executeUpdate();
            if (result > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    ticket.setTicketId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding ticket: " + e.getMessage());
        }
        return false;
    }

    public ArrayList<Ticket> getTicketsByEvent(int eventId) {
        ArrayList<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM Tickets WHERE event_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Ticket ticket = new Ticket(
                        rs.getInt("ticket_id"),
                        rs.getInt("event_id"),
                        rs.getString("ticket_type"),
                        rs.getDouble("price"),
                        rs.getInt("available_quantity")
                );
                tickets.add(ticket);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving tickets: " + e.getMessage());
        }
        return tickets;
    }

    public Ticket getTicketById(int ticketId) {
        String sql = "SELECT * FROM Tickets WHERE ticket_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, ticketId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Ticket(
                        rs.getInt("ticket_id"),
                        rs.getInt("event_id"),
                        rs.getString("ticket_type"),
                        rs.getDouble("price"),
                        rs.getInt("available_quantity")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error getting ticket: " + e.getMessage());
        }
        return null;
    }

    public boolean updateTicketQuantity(int ticketId, int newQuantity) {
        String sql = "UPDATE Tickets SET available_quantity = ? WHERE ticket_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newQuantity);
            pstmt.setInt(2, ticketId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating ticket: " + e.getMessage());
        }
        return false;
    }
}
