package models;

public class OrderDetail {

    private int orderDetailId;
    private int orderId;            // Foreign key - which order
    private int ticketId;           // Foreign key - which ticket
    private int quantity;
    private double priceAtPurchase;


    public OrderDetail(int orderDetailId, int orderId, int ticketId, int quantity, double priceAtPurchase) {
        this.orderDetailId = orderDetailId;
        this.orderId = orderId;
        this.ticketId = ticketId;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
    }

    public int getOrderDetailId() { return orderDetailId; }
    public void setOrderDetailId(int orderDetailId) {
        this.orderDetailId = orderDetailId;
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getTicketId() { return ticketId; }
    public void setTicketId(int ticketId) { this.ticketId = ticketId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPriceAtPurchase() { return priceAtPurchase; }
    public void setPriceAtPurchase(double priceAtPurchase) {
        this.priceAtPurchase = priceAtPurchase;
    }
}