package ucomponents;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.table.*;
import java.awt.event.*;
import javax.swing.border.*;

import model.*;
import model.Resident;
import utils.*;
import data.*;

public class ArchivePanel extends JPanel {
        private User panelUser;                           // Current user
        private List<ArchiveRecord> panelArchive;          // Archive list (from master file)
        private List<Resident> panelResidents;             // Residents list (from master file)
        private MainDashboard dashboard;                    // Reference to main dashboard
        private StyledTable archiveTable;                   // Table for displaying archives
        private DefaultTableModel tableModel;               // Table model
        private TableRowSorter<DefaultTableModel> sorter;   // Sorter for searching
        private StyledTextField searchField;                 // Search field
        
        // Constructor
        public ArchivePanel(User user, List<ArchiveRecord> archive, List<Resident> residents, MainDashboard dashboard) {
            this.panelUser = user;
            this.panelArchive = archive;
            this.panelResidents = residents;
            this.dashboard = dashboard;
            
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            // Header panel
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(Color.WHITE);
            headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
            
            JLabel titleLabel = new JLabel("Archived Residents");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            
            JLabel subtitleLabel = new JLabel("Deceased and transferred residents");
            subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            subtitleLabel.setForeground(Color.GRAY);
            
            JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 2));
            titlePanel.setBackground(Color.WHITE);
            titlePanel.add(titleLabel);
            titlePanel.add(subtitleLabel);
            
            // Search panel
            JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            searchPanel.setBackground(Color.WHITE);
            
            searchField = new StyledTextField(20);
            searchField.putClientProperty("JTextField.placeholderText", "Search archived residents...");
            searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) { searchArchive(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { searchArchive(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { searchArchive(); }
            });
            
            searchPanel.add(new JLabel("Search:"));
            searchPanel.add(searchField);
            
            headerPanel.add(titlePanel, BorderLayout.WEST);
            headerPanel.add(searchPanel, BorderLayout.EAST);
            
            // Table setup
            String[] columns = {"ID", "Full Name", "Age", "Sex", "Address", "Final Status", "Date Archived"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            archiveTable = new StyledTable(tableModel);
            sorter = new TableRowSorter<>(tableModel);
            archiveTable.setRowSorter(sorter);
            archiveTable.setRowHeight(28);
            
            // Set column widths
            archiveTable.getColumnModel().getColumn(0).setPreferredWidth(80);
            archiveTable.getColumnModel().getColumn(1).setPreferredWidth(180);
            archiveTable.getColumnModel().getColumn(2).setPreferredWidth(50);
            archiveTable.getColumnModel().getColumn(3).setPreferredWidth(70);
            archiveTable.getColumnModel().getColumn(4).setPreferredWidth(200);
            archiveTable.getColumnModel().getColumn(5).setPreferredWidth(100);
            archiveTable.getColumnModel().getColumn(6).setPreferredWidth(120);
            
            // Double-click to view details
            archiveTable.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        viewArchiveDetails();
                    }
                }
            });
            
            JScrollPane scrollPane = new JScrollPane(archiveTable);
            scrollPane.setBorder(new LineBorder(BarangayColors.BORDER_COLOR, 1));
            
            // Button panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
            buttonPanel.setBackground(Color.WHITE);
            
            StyledButton viewButton = new StyledButton("View Details", 
                BarangayColors.PRIMARY_BLUE, Color.WHITE);
            viewButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            viewButton.addActionListener(e -> viewArchiveDetails());
            
            StyledButton restoreButton = new StyledButton("Restore Resident", 
                new Color(40, 167, 69), Color.WHITE);
            restoreButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            restoreButton.addActionListener(e -> restoreSelected());
            
            StyledButton deleteButton = new StyledButton("Permanently Delete", 
                new Color(220, 53, 69), Color.WHITE);
            deleteButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            deleteButton.addActionListener(e -> permanentlyDelete());
            
            buttonPanel.add(viewButton);
            buttonPanel.add(restoreButton);
            if (panelUser instanceof Admin) { // Only admin can permanently delete
                buttonPanel.add(deleteButton);
            }
            
            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
            
            loadArchiveData(); // Load data from archive_records.dat
        }
        
        // Method to load archive data from list
        private void loadArchiveData() {
            tableModel.setRowCount(0);
            
            for (ArchiveRecord record : panelArchive) {
                Resident r = record.getResident();
                String formattedId = String.format("%06d", r.getResidentID());
                String archivedDate = DateUtils.formatDisplay(record.getArchivedDate().toLocalDate());
                
                tableModel.addRow(new Object[]{
                    formattedId,
                    r.getFullName(),
                    r.getAge(),
                    r.getSex(),
                    r.getAddress(),
                    record.getFinalStatus(),
                    archivedDate
                });
            }
        }
        
        // Method to search archive
        private void searchArchive() {
            String query = searchField.getText().toLowerCase().trim();
            if (query.isEmpty()) {
                sorter.setRowFilter(null);
                return;
            }
            
            List<RowFilter<Object, Object>> filters = new ArrayList<>();
            filters.add(RowFilter.regexFilter("(?i)" + query, 0, 1, 4, 5)); // Search in ID, Name, Address, Status
            
            sorter.setRowFilter(RowFilter.andFilter(filters));
        }
        
        // Method to view archive details
        private void viewArchiveDetails() {
            int selectedRow = archiveTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an archived record to view!");
                return;
            }
            
            int modelRow = archiveTable.convertRowIndexToModel(selectedRow);
            String idStr = (String) tableModel.getValueAt(modelRow, 0);
            int residentID = Integer.parseInt(idStr);
            
            for (ArchiveRecord record : panelArchive) {
                if (record.getResident().getResidentID() == residentID) {
                    ResidentDetailsDialog dialog = new ResidentDetailsDialog(
                        (JFrame) SwingUtilities.getWindowAncestor(this), record.getResident());
                    dialog.setVisible(true);
                    break;
                }
            }
        }
        
        // Method to restore selected resident
        private void restoreSelected() {
            if (!panelUser.canAccessAdminPanel()) {
                JOptionPane.showMessageDialog(this, "You don't have permission to restore residents!");
                return;
            }
            
            int selectedRow = archiveTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an archived record to restore!");
                return;
            }
            
            int modelRow = archiveTable.convertRowIndexToModel(selectedRow);
            String idStr = (String) tableModel.getValueAt(modelRow, 0);
            int residentID = Integer.parseInt(idStr);
            
            ArchiveRecord selectedRecord = null;
            for (ArchiveRecord record : panelArchive) {
                if (record.getResident().getResidentID() == residentID) {
                    selectedRecord = record;
                    break;
                }
            }
            
            if (selectedRecord != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "<html>Are you sure you want to restore:<br><b>" + 
                    selectedRecord.getResident().getFullName() + "</b>?</html>",
                    "Confirm Restore",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    Resident resident = selectedRecord.getResident();
                    resident.setStatus(Resident.ResidentStatus.ACTIVE);
                    panelResidents.add(resident);
                    panelArchive.remove(selectedRecord);
                    
                    // Save to files
                    SecureFileHandler.saveResidents(panelResidents); // Save to residents_secure.dat
                    SecureFileHandler.saveArchive(panelArchive);     // Save to archive_records.dat
                    SecureFileHandler.logActivity(panelUser.getUsername(), 
                        "RESIDENT_RESTORED: " + String.format("%06d", residentID)); // Log to system_logs.dat
                    
                    loadArchiveData(); // Refresh table
                    dashboard.refreshAllData(); // Refresh main dashboard
                    
                    JOptionPane.showMessageDialog(this, "Resident restored successfully!");
                }
            }
        }
        
        // Method to permanently delete selected record
        private void permanentlyDelete() {
            if (!(panelUser instanceof Admin)) {
                JOptionPane.showMessageDialog(this, "Only administrators can permanently delete records!");
                return;
            }
            
            int selectedRow = archiveTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an archived record to delete!");
                return;
            }
            
            int modelRow = archiveTable.convertRowIndexToModel(selectedRow);
            String idStr = (String) tableModel.getValueAt(modelRow, 0);
            int residentID = Integer.parseInt(idStr);
            
            ArchiveRecord selectedRecord = null;
            for (ArchiveRecord record : panelArchive) {
                if (record.getResident().getResidentID() == residentID) {
                    selectedRecord = record;
                    break;
                }
            }
            
            if (selectedRecord != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "<html><font color='red'><b>WARNING: This action cannot be undone!</b></font><br><br>" +
                    "Are you sure you want to permanently delete:<br><b>" + 
                    selectedRecord.getResident().getFullName() + "</b>?</html>",
                    "Confirm Permanent Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    panelArchive.remove(selectedRecord);
                    SecureFileHandler.saveArchive(panelArchive); // Save to archive_records.dat
                    SecureFileHandler.logActivity(panelUser.getUsername(), 
                        "RESIDENT_PERMANENTLY_DELETED: " + String.format("%06d", residentID)); // Log to system_logs.dat
                    
                    loadArchiveData(); // Refresh table
                    
                    JOptionPane.showMessageDialog(this, "Record permanently deleted!");
                }
            }
        }
    }
