package dao;

import models.Organizer;
import utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;

public class OrganizerDAO {
    private Connection conn;

    public OrganizerDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public boolean registerOrganizer(Organizer organizer) {
        String sql = "INSERT INTO Organizers (first_name, last_name, email, password) VALUES (?, ?, ?, ?)";
        String phoneSql = "INSERT INTO Organizer_Phones (organizer_id, phone_number) VALUES (?, ?)";

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, organizer.getFirstName());
                pstmt.setString(2, organizer.getLastName());
                pstmt.setString(3, organizer.getEmail());
                pstmt.setString(4, organizer.getPassword());

                pstmt.executeUpdate();
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    organizer.setId(rs.getInt(1));
                }
            }

            if (!organizer.getPhoneNumbers().isEmpty()) {
                try (PreparedStatement pstmt = conn.prepareStatement(phoneSql)) {
                    for (String phone : organizer.getPhoneNumbers()) {
                        pstmt.setInt(1, organizer.getId());
                        pstmt.setString(2, phone);
                        pstmt.addBatch();
                    }
                    pstmt.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error registering organizer: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }


    public Organizer validateLogin(String email, String password) {
        String sql = "SELECT * FROM Organizers WHERE email = ? AND password = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Organizer organizer = new Organizer(
                        rs.getInt("organizer_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email")
                );
                organizer.setPassword(rs.getString("password"));
                organizer.setCreatedAt(rs.getTimestamp("created_at"));
                loadPhoneNumbers(organizer);
                return organizer;
            }
        } catch (SQLException e) {
            System.err.println("Error validating organizer: " + e.getMessage());
        }
        return null;
    }

    public Organizer getOrganizerByEmail(String email) {
        String sql = "SELECT * FROM Organizers WHERE email = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Organizer organizer = new Organizer(
                        rs.getInt("organizer_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email")
                );

                organizer.setPassword(rs.getString("password"));
                organizer.setCreatedAt(rs.getTimestamp("created_at"));
                loadPhoneNumbers(organizer);
                return organizer;
            }
        } catch (SQLException e) {
            System.err.println("Error getting organizer: " + e.getMessage());
        }
        return null;
    }

    public Organizer getOrganizerById(int organizerId) {
        String sql = "SELECT * FROM Organizers WHERE organizer_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, organizerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Organizer organizer = new Organizer(
                        rs.getInt("organizer_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email")
                );

                organizer.setPassword(rs.getString("password"));
                organizer.setCreatedAt(rs.getTimestamp("created_at"));
                loadPhoneNumbers(organizer);
                return organizer;
            }
        } catch (SQLException e) {
            System.err.println("Error getting organizer: " + e.getMessage());
        }
        return null;
    }

    public ArrayList<Organizer> getAllOrganizers() {
        ArrayList<Organizer> organizers = new ArrayList<>();
        String sql = "SELECT * FROM Organizers";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Organizer organizer = new Organizer(
                        rs.getInt("organizer_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email")
                );

                organizer.setPassword(rs.getString("password"));
                organizer.setCreatedAt(rs.getTimestamp("created_at"));
                loadPhoneNumbers(organizer);
                organizers.add(organizer);
            }
        } catch (SQLException e) {
            System.err.println("Error getting organizers: " + e.getMessage());
        }
        return organizers;
    }

    private void loadPhoneNumbers(Organizer organizer) {
        String sql = "SELECT phone_number FROM Organizer_Phones WHERE organizer_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, organizer.getId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                organizer.addPhoneNumber(rs.getString("phone_number"));
            }
        } catch (SQLException e) {
            System.err.println("Error loading phone numbers: " + e.getMessage());
        }
    }
}