package models;

public class Ticket {
    private int ticketId;
    private int eventId;              // Foreign key - which event?
    private String ticketType;        // "Regular", "VIP", "Premium"
    private double price;
    private int availableQuantity;

    public Ticket(int ticketId, int eventId, String ticketType,double price, int availableQuantity){
        this.ticketId = ticketId;
        this.eventId = eventId;
        this.ticketType = ticketType;
        this.price = price;
        this.availableQuantity = availableQuantity;
    }

    public double calculateFinalPrice(int quantity) {
        return price * quantity;
    }

    public boolean isAvailable(int requestedQuantity) {
        return availableQuantity >= requestedQuantity;
    }

    public void reduceQuantity(int quantity) throws InsufficientTicketsException {
        if (quantity > availableQuantity) {
            throw new InsufficientTicketsException(
                    "Only " + availableQuantity + " tickets available"
            );
        }
        availableQuantity -= quantity;
    }

    public int getTicketId() { return ticketId; }
    public void setTicketId(int ticketId) { this.ticketId = ticketId; }

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getTicketType() { return ticketType; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    @Override
    public String toString() {
        return ticketType + " - Rs." + price + " (" + availableQuantity + " available)";
    }
}