package projectbp2.model;

import java.sql.Timestamp;

public class User {
    public enum Role {
        ADMIN("admin"), 
        KASIR("kasir");

        private final String dbValue;
        Role(String dbValue) { this.dbValue = dbValue; }
        public String getDbValue() { return dbValue; }
        
        public static Role fromDb(String dbValue) {
            for (Role role : values()) {
                if (role.dbValue.equals(dbValue)) {
                    return role;
                }
            }
            throw new IllegalArgumentException("Role tidak valid: " + dbValue);
        }
    }

    private int userId;
    private String username;
    private String password;
    private Role role;
    private String email;
    private boolean isActive;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Constructor
    public User(int userId, String username, String password, Role role, 
                String email, boolean isActive, Timestamp createdAt, Timestamp updatedAt) {
        this.userId = userId;
        setUsername(username);
        setPassword(password);
        this.role = role;
        setEmail(email);
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public String getEmail() { return email; }
    public boolean isActive() { return isActive; }
    public Timestamp getCreatedAt() { return createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }

    // Setters with validation
    public void setUserId(int userId) { this.userId = userId; }
    
    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong");
        }
        this.username = username;
    }
    
    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong");
        }
        this.password = password; // Note: Should be hashed in production
    }
    
    public void setRole(Role role) { this.role = role; }
    
    public void setEmail(String email) {
        if (email == null || !email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            throw new IllegalArgumentException("Email tidak valid");
        }
        this.email = email;
    }
    
    public void setActive(boolean isActive) { this.isActive = isActive; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}