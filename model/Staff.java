package model;

public class Staff extends User {
    private static final long serialVersionUID = 1L; // For serialization version control
    
    // Encapsulation: private field
    private int residentID; // Associated resident ID
    
    // Constructor
    public Staff(String username, String password, String email, String phone, int residentID) {
        super(username, password, "STAFF", email, phone);
        this.residentID = residentID;
    }
    
    // Implement abstract methods - polymorphism
    @Override
    public boolean canAccessAdminPanel() { return true; }
    @Override
    public boolean canManageUsers() { return false; }
    @Override
    public boolean canViewAllResidents() { return true; }
    
    // Getter method
    public int getResidentID() { return residentID; }
}