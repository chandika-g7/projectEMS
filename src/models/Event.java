package models;

import java.util.Date;

public class Event {
    private int eventId;
    private String title;
    private String description;
    private String city;
    private Date eventDate;
    private String status;          // planned, ongoing, completed, cancelled
    private int maxAttendance;
    private int venueId;            // Foreign key to Venues table
    private int organizerId;        // Foreign key to Organizers table
    private int adminId;            // Foreign key to Admins table

    public Event(int eventId, String title, String description, String city,Date eventDate, int maxAttendance){
        this.eventId = eventId;
        this.title = title;
        this.description = description;
        this.city = city;
        this.eventDate = eventDate;
        this.maxAttendance = maxAttendance;
        this.status = "planned";
    }

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Date getEventDate() { return eventDate; }
    public void setEventDate(Date eventDate) { this.eventDate = eventDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getMaxAttendance() { return maxAttendance; }
    public void setMaxAttendance(int maxAttendance) { this.maxAttendance = maxAttendance; }

    public int getVenueId() { return venueId; }
    public void setVenueId(int venueId) { this.venueId = venueId; }

    public int getOrganizerId() { return organizerId; }
    public void setOrganizerId(int organizerId) { this.organizerId = organizerId; }

    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }

    public boolean isActive() {
        return "planned".equals(status) || "ongoing".equals(status);
    }

    @Override
    public String toString() {
        return title + " - " + city + " (" + status + ")";
    }
}