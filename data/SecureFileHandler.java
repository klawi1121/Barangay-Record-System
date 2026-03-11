package data;
import java.io.*;
import java.util.*;
import javax.swing.*;
import java.time.*;
import java.time.format.*;
import java.security.*;
import model.*;
import utils.*;

public class SecureFileHandler {
    // File names - constants for file paths
    private static final String RESIDENTS_FILE = "residents_secure.dat";  // Master file for residents
    private static final String USERS_FILE = "users_secure.dat";          // Master file for users
    private static final String LOGS_FILE = "system_logs.dat";            // Transaction file for logs
    private static final String ARCHIVE_FILE = "archive_records.dat";     // Master file for archives
    private static final String COUNTER_FILE = "id_counter.dat";          // Transaction file for ID counter
    private static final String ENCRYPTION_KEY = "BARANGAY_SECURE_2024";  // Encryption key
    
    private static int nextResidentID = 1; // Counter for next resident ID
    
    // Static initializer - loads counter when class is loaded
    static {
        loadCounter();
    }
    
    // XOR encryption method - simple encryption for data security
    private static String encryptData(String data) {
        StringBuilder encrypted = new StringBuilder();
        for (int i = 0; i < data.length(); i++) {
            encrypted.append((char) (data.charAt(i) ^ ENCRYPTION_KEY.charAt(i % ENCRYPTION_KEY.length())));
        }
        return encrypted.toString();
    }
    
    // Decryption method (XOR is symmetric)
    private static String decryptData(String data) {
        return encryptData(data); // XOR encryption is its own inverse
    }
    
    // Getter for next resident ID formatted (6 digits)
    public static String getNextResidentIdFormatted() {
        return String.format("%06d", nextResidentID);
    }
    
    // Getter for next resident ID as integer
    public static int getNextResidentId() {
        return nextResidentID;
    }
    
    // Setter to increment resident ID
    public static void incrementResidentId() {
        nextResidentID++;
        saveCounter(); // Save to file
    }
    
    // Private method to save counter to file
    private static void saveCounter() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(COUNTER_FILE))) {
            oos.writeInt(nextResidentID);
        } catch (IOException e) {
            System.err.println("Error saving counter: " + e.getMessage());
        }
    }
    
    // Private method to load counter from file
    private static void loadCounter() {
        File file = new File(COUNTER_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(COUNTER_FILE))) {
                nextResidentID = ois.readInt();
            } catch (IOException e) {
                System.err.println("Error loading counter: " + e.getMessage());
            }
        }
    }
    
    // Method to save residents to master file
    public static void saveResidents(List<Resident> residents) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RESIDENTS_FILE))) {
            List<String> encryptedList = new ArrayList<>();
            for (Resident resident : residents) {
                if (resident.getStatus() == Resident.ResidentStatus.ACTIVE) { // Save only active residents
                    String data = serializeResident(resident);
                    encryptedList.add(encryptData(data));
                }
            }
            oos.writeObject(encryptedList);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving residents: " + e.getMessage());
        }
    }
    
    // Method to load residents from master file
    @SuppressWarnings("unchecked")
    public static List<Resident> loadResidents() {
        List<Resident> residents = new ArrayList<>();
        File file = new File(RESIDENTS_FILE);
        if (!file.exists()) return residents;
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(RESIDENTS_FILE))) {
            List<String> encryptedList = (List<String>) ois.readObject();
            for (String encrypted : encryptedList) {
                String decrypted = decryptData(encrypted);
                Resident resident = deserializeResident(decrypted);
                if (resident != null && resident.getStatus() == Resident.ResidentStatus.ACTIVE) {
                    residents.add(resident);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error loading residents: " + e.getMessage());
        }
        return residents;
    }
    
    // Method to save archive records to master file
    public static void saveArchive(List<ArchiveRecord> archive) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVE_FILE))) {
            List<String> encryptedList = new ArrayList<>();
            for (ArchiveRecord record : archive) {
                String data = serializeArchiveRecord(record);
                encryptedList.add(encryptData(data));
            }
            oos.writeObject(encryptedList);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving archive: " + e.getMessage());
        }
    }
    
    // Method to load archive records from master file
    @SuppressWarnings("unchecked")
    public static List<ArchiveRecord> loadArchive() {
        List<ArchiveRecord> archive = new ArrayList<>();
        File file = new File(ARCHIVE_FILE);
        if (!file.exists()) return archive;
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ARCHIVE_FILE))) {
            List<String> encryptedList = (List<String>) ois.readObject();
            for (String encrypted : encryptedList) {
                String decrypted = decryptData(encrypted);
                ArchiveRecord record = deserializeArchiveRecord(decrypted);
                if (record != null) {
                    archive.add(record);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error loading archive: " + e.getMessage());
        }
        return archive;
    }
    
    // Method to save users to master file
    public static void saveUsers(List<User> users) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            List<String> encryptedList = new ArrayList<>();
            for (User user : users) {
                String data = serializeUser(user);
                encryptedList.add(encryptData(data));
            }
            oos.writeObject(encryptedList);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving users: " + e.getMessage());
        }
    }
    
    // Method to load users from master file
    @SuppressWarnings("unchecked")
    public static List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            // Create default admin if no users file exists
            Admin defaultAdmin = new Admin("admin", "admin123", "admin@barangay.ph", "09123456789");
            users.add(defaultAdmin);
            saveUsers(users);
            return users;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
            List<String> encryptedList = (List<String>) ois.readObject();
            for (String encrypted : encryptedList) {
                String decrypted = decryptData(encrypted);
                User user = deserializeUser(decrypted);
                if (user != null) {
                    users.add(user);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error loading users: " + e.getMessage());
        }
        return users;
    }
    
    // Method to log activity to transaction file
    public static void logActivity(String username, String action) {
        try (FileWriter fw = new FileWriter(LOGS_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String logEntry = timestamp + "|" + username + "|" + action;
            String encrypted = encryptData(logEntry);
            bw.write(encrypted);
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error logging activity: " + e.getMessage());
        }
    }
    
    // Method to get login history for a user from transaction file
    public static List<String> getLoginHistory(String username) {
        List<String> history = new ArrayList<>();
        File file = new File(LOGS_FILE);
        if (!file.exists()) return history;
        
        try (BufferedReader br = new BufferedReader(new FileReader(LOGS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String decrypted = decryptData(line);
                if (decrypted.contains(username)) {
                    history.add(decrypted);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading logs: " + e.getMessage());
        }
        return history;
    }
    
    // Method to get all login history from transaction file (for admin view)
    public static List<String> getAllLoginHistory() {
        List<String> allLogs = new ArrayList<>();
        File file = new File(LOGS_FILE);
        if (!file.exists()) return allLogs;
        
        try (BufferedReader br = new BufferedReader(new FileReader(LOGS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String decrypted = decryptData(line);
                allLogs.add(decrypted);
            }
        } catch (IOException e) {
            System.err.println("Error reading logs: " + e.getMessage());
        }
        return allLogs;
    }
    
    // Private method to serialize Resident object to string
    private static String serializeResident(Resident resident) {
        StringBuilder membersData = new StringBuilder();
        for (HouseholdMember member : resident.getHouseholdMembers()) {
            membersData.append(member.getLastName()).append(",");
            membersData.append(member.getFirstName()).append(",");
            membersData.append(member.getQualifier() != null ? member.getQualifier() : "").append(",");
            membersData.append(member.getAge()).append(",");
            membersData.append(member.getBirthday()).append(",");
            membersData.append(member.getCivilStatus()).append(",");
            membersData.append(member.getSex()).append(",");
            membersData.append(member.getRelationship()).append(";");
        }
        
        // Convert birthday to storage format
        String birthday = resident.getBirthday();
        if (birthday != null && !birthday.isEmpty()) {
            try {
                LocalDate date = DateUtils.parseDisplay(birthday);
                birthday = DateUtils.formatStorage(date);
            } catch (DateTimeParseException e) {
                // Keep as is if parsing fails
            }
        }
        
        // Pipe-delimited format for all fields
        return String.join("|",
            String.valueOf(resident.getResidentID()),
            resident.getFirstName(),
            resident.getMInitial() != null ? resident.getMInitial() : "",
            resident.getLastName(),
            resident.getQualifier() != null ? resident.getQualifier() : "",
            String.valueOf(resident.getAge()),
            birthday != null ? birthday : "",
            resident.getSex() != null ? resident.getSex() : "",
            resident.getMedicalCondition() != null ? resident.getMedicalCondition() : "",
            String.valueOf(resident.getIncomeBracket()),
            resident.getMotherTongue() != null ? resident.getMotherTongue() : "",
            resident.getReligion() != null ? resident.getReligion() : "",
            resident.getEmployment() != null ? resident.getEmployment() : "",
            resident.getMaritalStatus() != null ? resident.getMaritalStatus() : "",
            resident.getAddress() != null ? resident.getAddress() : "",
            resident.getPosition() != null ? resident.getPosition() : "",
            resident.getContactNumber() != null ? resident.getContactNumber() : "",
            resident.getOccupation() != null ? resident.getOccupation() : "",
            String.valueOf(resident.getHouseholdHeadID()),
            String.valueOf(resident.isHouseholdHead()),
            resident.getStatus().toString(),
            resident.getCreatedAt().toString(),
            resident.getUpdatedAt().toString(),
            resident.getDeceasedAt() != null ? resident.getDeceasedAt().toString() : "",
            membersData.toString()
        );
    }
    
    // Private method to deserialize Resident from string
    private static Resident deserializeResident(String data) {
        try {
            String[] parts = data.split("\\|");
            if (parts.length < 24) return null;
            
            Resident resident;
            int residentID = Integer.parseInt(parts[0]);
            String firstName = parts[1];
            String mInitial = parts[2].isEmpty() ? "" : parts[2];
            String lastName = parts[3];
            String qualifier = parts[4].isEmpty() ? "" : parts[4];
            int age = Integer.parseInt(parts[5]);
            String birthday = parts[6];
            String sex = parts[7];
            String medicalCondition = parts[8];
            int incomeBracket = Integer.parseInt(parts[9]);
            String motherTongue = parts[10];
            String religion = parts[11];
            String employment = parts[12];
            String maritalStatus = parts[13];
            String address = parts[14];
            String position = parts[15];
            String contactNumber = parts[16];
            String occupation = parts[17];
            int householdHeadID = Integer.parseInt(parts[18]);
            boolean isHouseholdHead = Boolean.parseBoolean(parts[19]);
            
            // Convert birthday to display format
            if (birthday != null && !birthday.isEmpty()) {
                try {
                    LocalDate date = LocalDate.parse(birthday);
                    birthday = DateUtils.formatDisplay(date);
                } catch (DateTimeParseException e) {
                    // Keep as is if parsing fails
                }
            }
            
            // Create appropriate resident object based on household head status
            if (isHouseholdHead) {
                resident = new Resident(residentID, firstName, mInitial, lastName, qualifier,
                    age, birthday, sex, medicalCondition, incomeBracket, motherTongue, religion,
                    employment, maritalStatus, address, position, contactNumber, occupation);
            } else {
                resident = new Resident(residentID, firstName, mInitial, lastName, qualifier,
                    age, birthday, sex, medicalCondition, incomeBracket, motherTongue, religion,
                    employment, maritalStatus, address, position, contactNumber, occupation, householdHeadID);
            }
            
            // Set status
            resident.setStatus(Resident.ResidentStatus.valueOf(parts[20]));
            
            // Parse household members if present
            if (parts.length > 24) {
                String membersData = parts[24];
                if (!membersData.isEmpty()) {
                    String[] members = membersData.split(";");
                    for (String memberData : members) {
                        if (!memberData.isEmpty()) {
                            String[] memberParts = memberData.split(",");
                            if (memberParts.length >= 8) {
                                HouseholdMember member = new HouseholdMember(
                                    memberParts[0], memberParts[1], memberParts[2],
                                    Integer.parseInt(memberParts[3]), memberParts[4], 
                                    memberParts[5], memberParts[6], memberParts[7]
                                );
                                resident.addHouseholdMember(member);
                            }
                        }
                    }
                }
            }
            
            return resident;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // Private method to serialize ArchiveRecord to string
    private static String serializeArchiveRecord(ArchiveRecord record) {
        return serializeResident(record.getResident()) + "|" + 
               record.getArchivedDate().toString() + "|" + 
               record.getFinalStatus();
    }
    
    // Private method to deserialize ArchiveRecord from string
    private static ArchiveRecord deserializeArchiveRecord(String data) {
        try {
            int lastPipe = data.lastIndexOf("|");
            int secondLastPipe = data.lastIndexOf("|", lastPipe - 1);
            
            String residentData = data.substring(0, secondLastPipe);
            String archivedDateStr = data.substring(secondLastPipe + 1, lastPipe);
            String finalStatus = data.substring(lastPipe + 1);
            
            Resident resident = deserializeResident(residentData);
            LocalDateTime archivedDate = LocalDateTime.parse(archivedDateStr);
            
            ArchiveRecord record = new ArchiveRecord(resident, finalStatus);
            // Use reflection to set archivedDate since it's private
            java.lang.reflect.Field field = ArchiveRecord.class.getDeclaredField("archivedDate");
            field.setAccessible(true);
            field.set(record, archivedDate);
            
            return record;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // Private method to serialize User to string
    private static String serializeUser(User user) {
        StringBuilder sb = new StringBuilder();
        sb.append(user.getUsername()).append("|");
        sb.append(user.encryptedPassword).append("|");
        sb.append(user.getRole()).append("|");
        sb.append(user.getEmail()).append("|");
        sb.append(user.getPhone()).append("|");
        sb.append(user.isActive()).append("|");
        
        // Add subclass-specific data
        if (user instanceof Admin) {
            sb.append("ADMIN");
        } else if (user instanceof ResidentUser) {
            sb.append("RESIDENT|").append(((ResidentUser) user).getResidentID());
        } else if (user instanceof Staff) {
            sb.append("STAFF|").append(((Staff) user).getResidentID());
        }
        
        return sb.toString();
    }
    
    // Private method to deserialize User from string
    private static User deserializeUser(String data) {
        try {
            String[] parts = data.split("\\|");
            if (parts.length < 6) return null;
            
            String username = parts[0];
            String encryptedPassword = parts[1];
            String role = parts[2];
            String email = parts[3];
            String phone = parts[4];
            boolean active = Boolean.parseBoolean(parts[5]);
            
            User user;
            // Create appropriate user object based on role
            if ("ADMIN".equals(role)) {
                user = new Admin(username, "temp", email, phone);
                user.encryptedPassword = encryptedPassword;
            } else if ("STAFF".equals(role)) {
                int residentID = parts.length > 7 ? Integer.parseInt(parts[7]) : 0;
                user = new Staff(username, "temp", email, phone, residentID);
                user.encryptedPassword = encryptedPassword;
            } else if ("RESIDENT".equals(role)) {
                int residentID = parts.length > 7 ? Integer.parseInt(parts[7]) : 0;
                user = new ResidentUser(username, "temp", email, phone, residentID);
                user.encryptedPassword = encryptedPassword;
            } else {
                return null;
            }
            
            user.setActive(active);
            return user;
        } catch (Exception e) {
            return null;
        }
    }
}