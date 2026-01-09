package models;

public class RegularTicket extends Ticket {

    public RegularTicket(int ticketId, int eventId, double price, int availableQuantity) {
        super(ticketId, eventId, "Regular", price, availableQuantity);
    }

    @Override
    public double calculateFinalPrice(int quantity) {
        return getPrice() * quantity;
    }
}