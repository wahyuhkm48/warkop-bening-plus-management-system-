package projectbp2.service;

import projectbp2.dao.UserDAO;
import projectbp2.model.User;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;

public class UserService {
    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User login(String username, String password) throws SQLException {
        User user = userDAO.getUserByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        // Note: In production, use password hashing!
        if (!password.equals(user.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }

        return user;
    }

    public boolean register(User user) throws SQLException {
        // Validate input
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        // Set default values
        user.setActive(true);
        user.setCreatedAt(Timestamp.from(Instant.now()));
        user.setUpdatedAt(Timestamp.from(Instant.now()));

        return userDAO.createUser(user);
    }

    public boolean updateUser(User user) {
        try {
            user.setUpdatedAt(Timestamp.from(Instant.now()));
            return userDAO.updateUser(user);
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            return false;
        }
    }
}