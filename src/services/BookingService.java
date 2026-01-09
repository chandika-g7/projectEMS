package services;

import dao.*;
import models.*;
import java.util.ArrayList;

public class BookingService {
    private OrderDAO orderDAO;
    private TicketDAO ticketDAO;
    private EventDAO eventDAO;

    public BookingService() {
        this.orderDAO = new OrderDAO();
        this.ticketDAO = new TicketDAO();
        this.eventDAO = new EventDAO();
    }


    public Order bookTickets(int userId, int ticketId, int quantity, String paymentMethod)
            throws InvalidBookingException, InsufficientTicketsException {

        if (quantity <= 0) {
            throw new InvalidBookingException("Quantity must be greater than 0");
        }

        if (quantity > 20) {
            throw new InvalidBookingException("Cannot book more than 20 tickets at once");
        }

        Ticket ticket = getTicketById(ticketId);
        if (ticket == null) {
            throw new InvalidBookingException("Ticket not found");
        }


        Event event = eventDAO.getEventById(ticket.getEventId());
        if (event == null) {
            throw new InvalidBookingException("Event not found");
        }

        if (!event.isActive()) {
            throw new InvalidBookingException("Event is not active. Status: " + event.getStatus());
        }

        if (!ticket.isAvailable(quantity)) {
            throw new InsufficientTicketsException(
                    "Only " + ticket.getAvailableQuantity() + " tickets available"
            );
        }

        double totalAmount = ticket.calculateFinalPrice(quantity);

        Order order = new Order(0, userId, paymentMethod);
        order.setTotalAmount(totalAmount);
        order.setStatus("confirmed");


        OrderDetail detail = new OrderDetail(0, 0, ticketId, quantity, ticket.getPrice());
        order.addOrderDetail(detail);

        // Save to Database
        if (orderDAO.createOrder(order)) {
            ticket.reduceQuantity(quantity);
            ticketDAO.updateTicketQuantity(ticketId, ticket.getAvailableQuantity());
            return order;
        }

        return null;
    }

    private Ticket getTicketById(int ticketId) {
        ArrayList<Event> events = eventDAO.getAllEvents();

        for (Event event : events) {
            ArrayList<Ticket> tickets = ticketDAO.getTicketsByEvent(event.getEventId());
            for (Ticket ticket : tickets) {
                if (ticket.getTicketId() == ticketId) {
                    return ticket;
                }
            }
        }

        return null;
    }

    public ArrayList<Ticket> getTicketsForEvent(int eventId) {
        return ticketDAO.getTicketsByEvent(eventId);
    }

    public boolean checkAvailability(int ticketId, int quantity) {
        Ticket ticket = getTicketById(ticketId);
        if (ticket == null) {
            return false;
        }
        return ticket.isAvailable(quantity);
    }

    public boolean cancelBooking(int orderId) {
        return orderDAO.updateOrderStatus(orderId, "cancelled");
    }
}