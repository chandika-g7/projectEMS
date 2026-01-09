package dao;

import models.Order;
import models.OrderDetail;
import utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;

public class OrderDAO {
    private Connection conn;

    public OrderDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public boolean createOrder(Order order) {
        String orderSql = "INSERT INTO Orders (user_id, total_amount, status, payment_method) VALUES (?, ?, ?, ?)";
        String detailSql = "INSERT INTO Order_Details (order_id, ticket_id, quantity, price_at_purchase) VALUES (?, ?, ?, ?)";

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, order.getUserId());
                pstmt.setDouble(2, order.getTotalAmount());
                pstmt.setString(3, order.getStatus());
                pstmt.setString(4, order.getPaymentMethod());

                pstmt.executeUpdate();
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    order.setOrderId(rs.getInt(1));
                }
            }

            try (PreparedStatement pstmt = conn.prepareStatement(detailSql)) {
                for (OrderDetail detail : order.getOrderDetails()) {
                    pstmt.setInt(1, order.getOrderId());
                    pstmt.setInt(2, detail.getTicketId());
                    pstmt.setInt(3, detail.getQuantity());
                    pstmt.setDouble(4, detail.getPriceAtPurchase());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error creating order: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public ArrayList<Order> getOrdersByUser(int userId) {
        ArrayList<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM Orders WHERE user_id = ? ORDER BY order_date DESC";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Order order = new Order(
                        rs.getInt("order_id"),
                        rs.getInt("user_id"),
                        rs.getString("payment_method")
                );
                order.setTotalAmount(rs.getDouble("total_amount"));
                order.setStatus(rs.getString("status"));
                order.setOrderDate(rs.getTimestamp("order_date"));
                orders.add(order);
            }
        } catch (SQLException e) {
            System.err.println("Error getting user orders: " + e.getMessage());
        }
        return orders;
    }

    public boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE Orders SET status = ? WHERE order_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, orderId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating order status: " + e.getMessage());
            return false;
        }
    }

    public int getTicketIdForOrder(int orderId) {
        int ticketId = -1;
        String sql = "SELECT ticket_id FROM Order_Details WHERE order_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                ticketId = rs.getInt("ticket_id");
            }
        } catch (SQLException e) {
            System.err.println("Error getting ticket ID for order " + orderId + ": " + e.getMessage());
        }
        return ticketId;
    }
}
