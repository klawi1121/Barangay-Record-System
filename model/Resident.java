package model;

import java.io.*;
import java.time.*;
import java.util.*;
import java.time.format.*;
import utils.*;

public class Resident implements Serializable {
    private static final long serialVersionUID = 1L; // For serialization version control
    
    // Enum for resident status - encapsulation
    public enum ResidentStatus {
        ACTIVE, DECEASED, TRANSFERRED
    }
    
    // Encapsulation: private fields
    private int residentID;
    private String firstName;
    private String mInitial;           // Middle initial
    private String lastName;
    private String qualifier;           // Jr., Sr., III, etc.
    private int age;
    private String birthday;
    private String sex;
    private String medicalCondition;
    private int incomeBracket;
    private String motherTongue;
    private String religion;
    private String employment;
    private String maritalStatus;
    private String address;
    private String position;            // Position in household
    private String contactNumber;
    private String occupation;
    private int householdHeadID;        // ID of household head (0 if self is head)
    private boolean isHouseholdHead;
    private ResidentStatus status;
    private LocalDateTime createdAt;    // Timestamp when record created
    private LocalDateTime updatedAt;    // Timestamp when last updated
    private LocalDateTime deceasedAt;   // Timestamp when marked deceased
    private List<HouseholdMember> householdMembers; // List of other household members
    
    // Constructor for household head
    public Resident(int residentID, String firstName, String mInitial, String lastName, String qualifier,
                   int age, String birthday, String sex, String medicalCondition,
                   int incomeBracket, String motherTongue, String religion,
                   String employment, String maritalStatus, String address,
                   String position, String contactNumber, String occupation) {
        this.residentID = residentID;
        this.firstName = firstName;
        this.mInitial = mInitial;
        this.lastName = lastName;
        this.qualifier = qualifier;
        this.age = age;
        this.birthday = birthday;
        this.sex = sex;
        this.medicalCondition = medicalCondition;
        this.incomeBracket = incomeBracket;
        this.motherTongue = motherTongue;
        this.religion = religion;
        this.employment = employment;
        this.maritalStatus = maritalStatus;
        this.address = address;
        this.position = position;
        this.contactNumber = contactNumber;
        this.occupation = occupation;
        this.householdHeadID = 0;
        this.isHouseholdHead = true;
        this.status = ResidentStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.householdMembers = new ArrayList<>();
    }
    
    // Constructor for household member
    public Resident(int residentID, String firstName, String mInitial, String lastName, String qualifier,
                   int age, String birthday, String sex, String medicalCondition,
                   int incomeBracket, String motherTongue, String religion,
                   String employment, String maritalStatus, String address,
                   String position, String contactNumber, String occupation, int householdHeadID) {
        this(residentID, firstName, mInitial, lastName, qualifier, age, birthday, sex, medicalCondition,
             incomeBracket, motherTongue, religion, employment, maritalStatus, address,
             position, contactNumber, occupation);
        this.householdHeadID = householdHeadID;
        this.isHouseholdHead = false;
    }
    
    // Getters and Setters - encapsulation
    public int getResidentID() { return residentID; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; this.updatedAt = LocalDateTime.now(); }
    public String getMInitial() { return mInitial; }
    public void setMInitial(String mInitial) { this.mInitial = mInitial; this.updatedAt = LocalDateTime.now(); }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; this.updatedAt = LocalDateTime.now(); }
    public String getQualifier() { return qualifier; }
    public void setQualifier(String qualifier) { this.qualifier = qualifier; this.updatedAt = LocalDateTime.now(); }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; this.updatedAt = LocalDateTime.now(); }
    public String getBirthday() { return birthday; }
    public void setBirthday(String birthday) { 
        this.birthday = birthday; 
        this.updatedAt = LocalDateTime.now();
        calculateAgeFromBirthday(); // Auto-calculate age from birthday
    }
    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; this.updatedAt = LocalDateTime.now(); }
    public String getMedicalCondition() { return medicalCondition; }
    public void setMedicalCondition(String medicalCondition) { this.medicalCondition = medicalCondition; this.updatedAt = LocalDateTime.now(); }
    public int getIncomeBracket() { return incomeBracket; }
    public void setIncomeBracket(int incomeBracket) { this.incomeBracket = incomeBracket; this.updatedAt = LocalDateTime.now(); }
    public String getMotherTongue() { return motherTongue; }
    public void setMotherTongue(String motherTongue) { this.motherTongue = motherTongue; this.updatedAt = LocalDateTime.now(); }
    public String getReligion() { return religion; }
    public void setReligion(String religion) { this.religion = religion; this.updatedAt = LocalDateTime.now(); }
    public String getEmployment() { return employment; }
    public void setEmployment(String employment) { this.employment = employment; this.updatedAt = LocalDateTime.now(); }
    public String getMaritalStatus() { return maritalStatus; }
    public void setMaritalStatus(String maritalStatus) { this.maritalStatus = maritalStatus; this.updatedAt = LocalDateTime.now(); }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; this.updatedAt = LocalDateTime.now(); }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; this.updatedAt = LocalDateTime.now(); }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; this.updatedAt = LocalDateTime.now(); }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; this.updatedAt = LocalDateTime.now(); }
    public int getHouseholdHeadID() { return householdHeadID; }
    public void setHouseholdHeadID(int householdHeadID) { this.householdHeadID = householdHeadID; this.updatedAt = LocalDateTime.now(); }
    public boolean isHouseholdHead() { return isHouseholdHead; }
    public void setHouseholdHead(boolean isHouseholdHead) { this.isHouseholdHead = isHouseholdHead; this.updatedAt = LocalDateTime.now(); }
    public ResidentStatus getStatus() { return status; }
    public void setStatus(ResidentStatus status) { this.status = status; this.updatedAt = LocalDateTime.now(); }
    public LocalDateTime getDeceasedAt() { return deceasedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<HouseholdMember> getHouseholdMembers() { return householdMembers; }
    public void setHouseholdMembers(List<HouseholdMember> members) { this.householdMembers = members; this.updatedAt = LocalDateTime.now(); }
    
    // Method to add household member
    public void addHouseholdMember(HouseholdMember member) {
        this.householdMembers.add(member);
        this.updatedAt = LocalDateTime.now();
    }
    
    // Private method to calculate age from birthday
    private void calculateAgeFromBirthday() {
        if (birthday != null && !birthday.isEmpty()) {
            try {
                LocalDate birthDate = DateUtils.parseDisplay(birthday);
                LocalDate currentDate = LocalDate.now();
                this.age = Period.between(birthDate, currentDate).getYears();
            } catch (DateTimeParseException e) {
                // If parsing fails, keep the existing age
            }
        }
    }
    
    // Method to get full name with middle initial and qualifier
    public String getFullName() {
        String name = firstName + " " + lastName;
        if (mInitial != null && !mInitial.isEmpty()) {
            name = firstName + " " + mInitial + ". " + lastName;
        }
        if (qualifier != null && !qualifier.trim().isEmpty()) {
            name += " " + qualifier;
        }
        return name;
    }
    
    // Method to get household size (head + members)
    public int getHouseholdSize() {
        return householdMembers.size() + 1;
    }
    
    // Method to check if resident is active
    public boolean isActive() {
        return status == ResidentStatus.ACTIVE;
    }
    
    // Method to get total population (head + members)
    public int getTotalPopulation() {
        return 1 + householdMembers.size();
    }
}