package model;

import java.io.*;

public class HouseholdMember implements Serializable {
    private static final long serialVersionUID = 2L; // For serialization version control
    
    // Encapsulation: private fields
    private String lastName;
    private String firstName;
    private String qualifier;      // Jr., Sr., III, etc.
    private int age;
    private String birthday;
    private String civilStatus;
    private String sex;
    private String relationship;    // Relationship to household head
    
    // Constructor - setter method
    public HouseholdMember(String lastName, String firstName, String qualifier, int age, 
                          String birthday, String civilStatus, String sex, String relationship) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.qualifier = qualifier;
        this.age = age;
        this.birthday = birthday;
        this.civilStatus = civilStatus;
        this.sex = sex;
        this.relationship = relationship;
    }
    
    // Getter methods - encapsulation
    public String getLastName() { return lastName; }
    public String getFirstName() { return firstName; }
    public String getQualifier() { return qualifier; }
    public int getAge() { return age; }
    public String getBirthday() { return birthday; }
    public String getCivilStatus() { return civilStatus; }
    public String getSex() { return sex; }
    public String getRelationship() { return relationship; }
    
    // Method to get full name with qualifier
    public String getFullName() {
        String name = firstName + " " + lastName;
        if (qualifier != null && !qualifier.trim().isEmpty()) {
            name += " " + qualifier;
        }
        return name;
    }
}
