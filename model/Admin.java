package model;

import java.time.*;
import java.security.*;

public class Admin extends User {
    private static final long serialVersionUID = 1L; // For serialization version control
    
    // Encapsulation: private fields
    private int otpAttempts;            // Number of OTP attempts
    private String currentOTP;          // Current OTP code
    private LocalDateTime otpExpiry;    // OTP expiry time
    private static final int MAX_OTP_ATTEMPTS = 3;      // Max OTP attempts
    private static final int OTP_VALID_MINUTES = 5;     // OTP validity duration
    private int loginCount;              // Number of logins
    
    // Constructor
    public Admin(String username, String password, String email, String phone) {
        super(username, password, "ADMIN", email, phone);
        this.otpAttempts = 0;
        this.loginCount = 0;
    }
    
    // Implement abstract methods - polymorphism
    @Override
    public boolean canAccessAdminPanel() { return true; }
    @Override
    public boolean canManageUsers() { return true; }
    @Override
    public boolean canViewAllResidents() { return true; }
    
    // Method to check if OTP is required (every 5 logins or after max attempts)
    public boolean requiresOTP() {
        return loginCount % 5 == 0 || otpAttempts >= MAX_OTP_ATTEMPTS;
    }
    
    // Method to generate new OTP
    public String generateOTP() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000); // Generate 6-digit OTP
        currentOTP = String.valueOf(otp);
        otpExpiry = LocalDateTime.now().plusMinutes(OTP_VALID_MINUTES);
        otpAttempts = 0;
        return currentOTP;
    }
    
    // Method to verify OTP
    public boolean verifyOTP(String otp) {
        if (currentOTP == null || otpExpiry == null) return false;
        if (LocalDateTime.now().isAfter(otpExpiry)) {
            currentOTP = null;
            return false;
        }
        if (currentOTP.equals(otp)) {
            loginCount++;
            currentOTP = null;
            otpAttempts = 0;
            return true;
        } else {
            otpAttempts++;
            if (otpAttempts >= MAX_OTP_ATTEMPTS) currentOTP = null;
            return false;
        }
    }
    
    // Method to increment login count
    public void incrementLoginCount() {
        loginCount++;
    }
}
