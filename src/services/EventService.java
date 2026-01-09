package services;

import dao.EventDAO;
import models.Event;
import java.util.ArrayList;

public class EventService {
    private EventDAO eventDAO;

    public EventService() {
        this.eventDAO = new EventDAO();
    }

    public boolean createEvent(Event event) {
        if (event.getTitle() == null || event.getTitle().trim().isEmpty()) {
            System.err.println("Event title cannot be empty");
            return false;
        }

        if (event.getMaxAttendance() <= 0) {
            System.err.println("Max attendance must be greater than 0");
            return false;
        }

        return eventDAO.addEvent(event);
    }

    public ArrayList<Event> getAllEvents() {
        return eventDAO.getAllEvents();
    }

    public Event getEventById(int eventId) {
        return eventDAO.getEventById(eventId);
    }

    public ArrayList<Event> getEventsByOrganizer(int organizerId) {
        return eventDAO.getEventsByOrganizer(organizerId);
    }

    public boolean updateEvent(Event event) {
        if (event.getEventId() <= 0) {
            System.err.println("Invalid event ID");
            return false;
        }
        return eventDAO.updateEvent(event);
    }

    public boolean updateEventByOrganizer(Event event, int organizerId) {
        Event existingEvent = eventDAO.getEventById(event.getEventId());

        if (existingEvent == null) {
            System.err.println("Event not found");
            return false;
        }

        if (existingEvent.getOrganizerId() != organizerId) {
            System.err.println("Permission Denied: You are not the owner of this event.");
            return false;
        }

        return eventDAO.updateEvent(event);
    }

    public boolean deleteEvent(int eventId) {
        return eventDAO.deleteEvent(eventId);
    }

    public boolean cancelEvent(int eventId) {
        Event event = eventDAO.getEventById(eventId);
        if (event != null) {
            event.setStatus("cancelled");
            return eventDAO.updateEvent(event);
        }
        return false;
    }
}
