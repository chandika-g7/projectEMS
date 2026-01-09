package services;

import dao.UserDAO;
import models.User;
import java.util.ArrayList;
import java.util.regex.Pattern;
import models.InvalidBookingException;


public class UserService {
    private UserDAO userDAO;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^0[0-9]{9}$"  // 0XXXXXXXXX (10 digits starting with 0)
    );

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public User registerUser(String firstName, String lastName, String email, String phoneNumber, String password)
            throws InvalidBookingException {

        // VALIDATION
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new InvalidBookingException("First name is required");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new InvalidBookingException("Email is required");
        }

        if (!isValidEmail(email)) {
            throw new InvalidBookingException("Invalid email format");
        }

        User existingUser = userDAO.getUserByEmail(email);
        if (existingUser != null) {
            throw new InvalidBookingException("Email already registered");
        }

        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            if (!isValidPhoneNumber(phoneNumber)) {
                throw new InvalidBookingException(
                        "Invalid phone number format. Use: 0XXXXXXXXX (10 digits)"
                );
            }
        }

        if (password == null || password.trim().isEmpty()) {
            throw new InvalidBookingException("Password is required");
        }

        if (password.length() < 6) {
            throw new InvalidBookingException("Password must be at least 6 characters long");
        }

        if (password.length() > 50) {
            throw new InvalidBookingException("Password must not exceed 50 characters");
        }


        User user = new User(0, firstName, lastName, email);
        user.setPassword(password);

        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            user.addPhoneNumber(phoneNumber);
        }


        boolean success = userDAO.registerUser(user);

        if (success) {
            return user;
        }

        return null;
    }

    public User getUserByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        return userDAO.getUserByEmail(email);
    }


    public User getUserById(int userId) {
        return userDAO.getUserById(userId);
    }

    public ArrayList<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public boolean updateUserProfile(User user) {
        if (user == null || user.getId() <= 0) {
            return false;
        }

        if (!isValidEmail(user.getEmail())) {
            return false;
        }

        System.out.println("Update user functionality - to be implemented in UserDAO");
        return false;
    }

    public boolean userExists(int userId) {
        return getUserById(userId) != null;
    }


    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phoneNumber.trim()).matches();
    }

    public boolean addPhoneNumber(int userId, String phoneNumber) {
        if (!isValidPhoneNumber(phoneNumber)) {
            return false;
        }

        User user = getUserById(userId);
        if (user == null) {
            return false;
        }

        user.addPhoneNumber(phoneNumber);

        System.out.println("Save phone number to database - to be implemented");

        return true;
    }

    public ArrayList<User> searchUsersByName(String searchTerm) {
        ArrayList<User> results = new ArrayList<>();

        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return results;
        }

        String search = searchTerm.toLowerCase();
        ArrayList<User> allUsers = userDAO.getAllUsers();

        for (User user : allUsers) {
            String fullName = user.getFullName().toLowerCase();
            if (fullName.contains(search)) {
                results.add(user);
            }
        }

        return results;
    }
}