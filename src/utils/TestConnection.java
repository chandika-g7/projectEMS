package utils;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("Testing database connection...");
        DatabaseConnection.getInstance();
        System.out.println("If you see ✅ above, connection works!");
    }
}