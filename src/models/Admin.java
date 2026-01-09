package models;

public class Admin extends Person {
    private String password;

    public Admin(int id, String name, String password) {
        super(id, name, null, null);
        this.password = password;
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean validatePassword(String password) {
        return this.password.equals(password);
    }

    @Override
    public String toString() {
        return "Admin: " + getFirstName() + " (ID: " + getId() + ")";
    }
}