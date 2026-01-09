package dao;

import models.Venue;
import utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;

public class    VenueDAO {
    private Connection conn;

    public VenueDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public boolean addVenue(Venue venue) {
        String sql = "INSERT INTO Venues (name, address, city, type, capacity) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, venue.getName());
            pstmt.setString(2, venue.getAddress());
            pstmt.setString(3, venue.getCity());
            pstmt.setString(4, venue.getType());
            pstmt.setInt(5, venue.getCapacity());

            int result = pstmt.executeUpdate();
            if (result > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    venue.setVenueId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding venue: " + e.getMessage());
        }
        return false;
    }

    public ArrayList<Venue> getAllVenues() {
        ArrayList<Venue> venues = new ArrayList<>();
        String sql = "SELECT * FROM Venues";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Venue venue = new Venue(
                        rs.getInt("venue_id"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("city"),
                        rs.getString("type"),
                        rs.getInt("capacity")
                );
                venues.add(venue);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving venues: " + e.getMessage());
        }
        return venues;
    }

    public Venue getVenueById(int venueId) {
        String sql = "SELECT * FROM Venues WHERE venue_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, venueId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Venue(
                        rs.getInt("venue_id"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("city"),
                        rs.getString("type"),
                        rs.getInt("capacity")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error getting venue: " + e.getMessage());
        }
        return null;
    }
}
