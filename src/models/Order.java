package models;

import java.util.ArrayList;
import java.util.Date;

public class Order {

    private int orderId;
    private int userId;                          // Foreign key
    private double totalAmount;
    private String status;
    private String paymentMethod;                // "cash", "card", "online"
    private Date orderDate;
    private ArrayList<OrderDetail> orderDetails; // List of items in this order

    public Order(int orderId, int userId, String paymentMethod) {
        this.orderId = orderId;
        this.userId = userId;
        this.paymentMethod = paymentMethod;
        this.status = "pending";
        this.orderDate = new Date();
        this.orderDetails = new ArrayList<>();
        this.totalAmount = 0.0;
    }


    public void addOrderDetail(OrderDetail detail) {
        orderDetails.add(detail);
        calculateTotal();
    }


    private void calculateTotal() {
        totalAmount = 0;
        for (OrderDetail detail : orderDetails) {
            totalAmount += detail.getPriceAtPurchase() * detail.getQuantity();
        }
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }

    public ArrayList<OrderDetail> getOrderDetails() { return orderDetails; }
}