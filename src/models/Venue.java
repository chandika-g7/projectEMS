package models;

public class Venue {
    private int venueId;
    private String name;
    private String address;
    private String city;
    private String type;
    private int capacity;

    public Venue(int venueId, String name, String address, String city, String type, int capacity) {
        this.venueId = venueId;
        this.name = name;
        this.address = address;
        this.city = city;
        this.type = type;
        this.capacity = capacity;
    }

    public int getVenueId() { return venueId; }
    public void setVenueId(int venueId) { this.venueId = venueId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }


    @Override
    public String toString() {
        return name + " (" + city + ") - Capacity: " + capacity;
    }
}