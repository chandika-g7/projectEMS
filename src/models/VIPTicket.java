package models;

public class VIPTicket extends Ticket {
    private String vipPerks;

    public VIPTicket(int ticketId, int eventId, double price, int availableQuantity, String vipPerks) {
        super(ticketId, eventId, "VIP", price, availableQuantity);
        this.vipPerks = vipPerks;
    }

    @Override
    public double calculateFinalPrice(int quantity) {
        return getPrice() * quantity;
    }

    public String getVipPerks() { return vipPerks; }
    public void setVipPerks(String vipPerks) { this.vipPerks = vipPerks; }

    @Override
    public String toString() {
        return super.toString() + " | Perks: " + vipPerks;
    }
}