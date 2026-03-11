package ucomponents;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.table.*;
import java.util.Map;
import java.util.HashMap;
import java.awt.event.*;
import javax.swing.border.*;
import java.time.*;
import java.time.format.*;


class UserManagementPanel extends JPanel {
        private User panelUser;                       // Current user
        private List<User> panelUsers;                 // Users list (from master file)
        private StyledTable usersTable;                 // Table for displaying users
        private DefaultTableModel tableModel;           // Table model
        
        // Constructor
        public UserManagementPanel(User user, List<User> users) {
            this.panelUser = user;
            this.panelUsers = users;
            
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            // Header
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(Color.WHITE);
            headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
            
            JLabel titleLabel = new JLabel("User Management");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            
            JLabel subtitleLabel = new JLabel("Manage system users and permissions");
            subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            subtitleLabel.setForeground(Color.GRAY);
            
            JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 2));
            titlePanel.setBackground(Color.WHITE);
            titlePanel.add(titleLabel);
            titlePanel.add(subtitleLabel);
            
            // Toolbar
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            toolbar.setBackground(Color.WHITE);
            
            StyledButton removeButton = new StyledButton("Remove User", 
                new Color(220, 53, 69), Color.WHITE);
            removeButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            removeButton.addActionListener(e -> removeSelectedUser());
            
            StyledButton toggleButton = new StyledButton("Toggle Status", 
                BarangayColors.PRIMARY_BLUE, Color.WHITE);
            toggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            toggleButton.addActionListener(e -> toggleUserStatus());
            
            toolbar.add(toggleButton);
            toolbar.add(removeButton);
            
            headerPanel.add(titlePanel, BorderLayout.WEST);
            headerPanel.add(toolbar, BorderLayout.EAST);
            
            // Table setup
            String[] columns = {"Username", "Role", "Email", "Phone", "Resident ID", "Status"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            usersTable = new StyledTable(tableModel);
            usersTable.setRowHeight(28);
            usersTable.getColumnModel().getColumn(0).setPreferredWidth(120);
            usersTable.getColumnModel().getColumn(1).setPreferredWidth(80);
            usersTable.getColumnModel().getColumn(2).setPreferredWidth(180);
            usersTable.getColumnModel().getColumn(3).setPreferredWidth(100);
            usersTable.getColumnModel().getColumn(4).setPreferredWidth(80);
            usersTable.getColumnModel().getColumn(5).setPreferredWidth(80);
            
            JScrollPane scrollPane = new JScrollPane(usersTable);
            scrollPane.setBorder(new LineBorder(BarangayColors.BORDER_COLOR, 1));
            
            add(headerPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            
            loadUsersData(); // Load data from users_secure.dat
        }
        
        // Method to load users data into table
        private void loadUsersData() {
            tableModel.setRowCount(0);
            for (User user : panelUsers) {
                String status = user.isActive() ? "Active" : "Inactive";
                String residentId = "";
                
                if (user instanceof Staff) {
                    residentId = String.valueOf(((Staff) user).getResidentID());
                } else if (user instanceof ResidentUser) {
                    residentId = String.valueOf(((ResidentUser) user).getResidentID());
                } else {
                    residentId = "N/A";
                }
                
                tableModel.addRow(new Object[]{
                    user.getUsername(),
                    user.getRole(),
                    user.getEmail(),
                    user.getPhone(),
                    residentId,
                    status
                });
            }
        }
        
        // Method to remove selected user
        private void removeSelectedUser() {
            int selectedRow = usersTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Please select a user to remove!", 
                    "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int modelRow = usersTable.convertRowIndexToModel(selectedRow);
            String username = (String) tableModel.getValueAt(modelRow, 0);
            
            // Prevent removing own account
            if (username.equals(panelUser.getUsername())) {
                JOptionPane.showMessageDialog(this, 
                    "You cannot remove your own account!", 
                    "Operation Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Prevent removing default admin
            if (username.equals("admin")) {
                JOptionPane.showMessageDialog(this, 
                    "The default admin account cannot be removed!", 
                    "Operation Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "<html>Are you sure you want to remove user:<br><b>" + username + "</b>?</html>",
                "Confirm Removal", 
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                panelUsers.removeIf(u -> u.getUsername().equals(username));
                SecureFileHandler.saveUsers(panelUsers); // Save to users_secure.dat
                SecureFileHandler.logActivity(panelUser.getUsername(), "USER_REMOVED: " + username); // Log to system_logs.dat
                loadUsersData();
                JOptionPane.showMessageDialog(this, 
                    "User removed successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        
        // Method to toggle user status (active/inactive)
        private void toggleUserStatus() {
            int selectedRow = usersTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Please select a user!", 
                    "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int modelRow = usersTable.convertRowIndexToModel(selectedRow);
            String username = (String) tableModel.getValueAt(modelRow, 0);
            
            // Prevent changing own status
            if (username.equals(panelUser.getUsername())) {
                JOptionPane.showMessageDialog(this, 
                    "You cannot change your own account status!", 
                    "Operation Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            for (User user : panelUsers) {
                if (user.getUsername().equals(username)) {
                    String newStatus = user.isActive() ? "deactivate" : "activate";
                    int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to " + newStatus + " user: " + username + "?",
                        "Confirm Status Change", 
                        JOptionPane.YES_NO_OPTION);
                    
                    if (confirm == JOptionPane.YES_OPTION) {
                        user.setActive(!user.isActive());
                        SecureFileHandler.saveUsers(panelUsers); // Save to users_secure.dat
                        SecureFileHandler.logActivity(panelUser.getUsername(), 
                            "USER_STATUS_CHANGED: " + username); // Log to system_logs.dat
                        loadUsersData();
                        
                        String message = user.isActive() ? 
                            "User activated successfully!" : "User deactivated successfully!";
                        JOptionPane.showMessageDialog(this, message, 
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                    break;
                }
            }
        }
    }
