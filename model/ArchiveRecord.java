package model;

import java.io.*;
import java.time.*;

public class ArchiveRecord implements Serializable {
    private static final long serialVersionUID = 1L; // For serialization version control
    private Resident resident;      // The archived resident - getter below
    private LocalDateTime archivedDate; // Date when archived - getter below
    private String finalStatus;     // Final status (DECEASED/TRANSFERRED) - getter below
    
    // Constructor - setter method
    public ArchiveRecord(Resident resident, String finalStatus) {
        this.resident = resident;
        this.archivedDate = LocalDateTime.now();
        this.finalStatus = finalStatus;
    }
    
    // Getter methods - encapsulation
    public Resident getResident() { return resident; }
    public LocalDateTime getArchivedDate() { return archivedDate; }
    public String getFinalStatus() { return finalStatus; }
}