package dao;

import models.Admin;
import utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;

public class AdminDAO {
    private Connection conn;

    public AdminDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public Admin validateLogin(String name, String password) {
        String sql = "SELECT * FROM Admins WHERE name = ? AND password = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Admin(
                        rs.getInt("admin_id"),
                        rs.getString("name"),
                        rs.getString("password")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error validating admin: " + e.getMessage());
        }
        return null;
    }

    public boolean createAdmin(Admin admin) {
        String sql = "INSERT INTO Admins (name, password) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, admin.getFullName());
            pstmt.setString(2, admin.getPassword());

            int result = pstmt.executeUpdate();
            if (result > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    admin.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating admin: " + e.getMessage());
        }
        return false;
    }

    public ArrayList<Admin> getAllAdmins() {
        ArrayList<Admin> admins = new ArrayList<>();
        String sql = "SELECT * FROM Admins";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                Admin admin = new Admin(
                        rs.getInt("admin_id"),
                        rs.getString("name"),
                        rs.getString("password")
                );
                admins.add(admin);
            }
        } catch (SQLException e) {
            System.err.println("Error loading admins: " + e.getMessage());
        }
        return admins;
    }
}
