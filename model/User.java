package model;

import java.io.*;
import java.security.*;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L; // For serialization version control
    
    // Encapsulation: protected fields (accessible to subclasses)
    protected String username;
    protected String encryptedPassword;
    protected String role;
    protected String email;
    protected String phone;
    protected boolean isActive;
    
    // Constructor - setter method
    public User(String username, String password, String role, String email, String phone) {
        this.username = username;
        this.encryptedPassword = encryptPassword(password);
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.isActive = true;
    }
    
    // Abstract methods - abstraction (to be implemented by subclasses)
    public abstract boolean canAccessAdminPanel();
    public abstract boolean canManageUsers();
    public abstract boolean canViewAllResidents();
    
    // Method to encrypt password using SHA-256
    protected String encryptPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            return password; // Fallback if encryption fails
        }
    }
    
    // Method to verify password against stored hash
    public boolean verifyPassword(String password) {
        return this.encryptedPassword.equals(encryptPassword(password));
    }
    
    // Getter methods - encapsulation
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public void setEncryptedPassword(String newPassword) {
        this.encryptedPassword = encryptPassword(newPassword);
    }

    public String getEncryptedPassword() {
        return encryptedPassword;
    }
}
