package models;

import java.util.ArrayList;
import java.util.Date;

public class Organizer extends Person {
    private Date createdAt;
    private String password;
    private ArrayList<String> phoneNumbers;

    public Organizer(int id, String firstName, String lastName, String email) {
        super(id, firstName, lastName, email);
        this.phoneNumbers = new ArrayList<>();
        this.createdAt = new Date();
    }


    @Override
    public String getRole() {
        return "Organizer";
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean validatePassword(String password) {
        return this.password != null && this.password.equals(password);
    }

    public void addPhoneNumber(String phone) {
        phoneNumbers.add(phone);
    }

    public ArrayList<String> getPhoneNumbers() {
        return phoneNumbers;
    }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}