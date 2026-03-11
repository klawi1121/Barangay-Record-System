package ucomponents;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import javax.swing.table.*;
import javax.swing.border.*;

import data.*;
import model.*;
import utils.*;

class AccountSettingsPanel extends JPanel {
        private User settingsUser;                   // Current user
        private List<User> allUsers;                  // All users list (from master file)
        private List<ArchiveRecord> allArchive;        // Archive list for reference
        
        // Constructor
        public AccountSettingsPanel(User user, List<User> users, List<ArchiveRecord> archive) {
            this.settingsUser = user;
            this.allUsers = users;
            this.allArchive = archive;
            
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(Color.WHITE);
            
            JLabel titleLabel = new JLabel("Account Settings");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
            
            // User information card
            JPanel userCard = new JPanel(new BorderLayout());
            userCard.setBackground(Color.WHITE);
            userCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BarangayColors.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            
            JPanel userInfoPanel = new JPanel(new GridLayout(0, 2, 10, 8));
            userInfoPanel.setBackground(Color.WHITE);
            
            addUserInfoRow(userInfoPanel, "Username:", settingsUser.getUsername());
            addUserInfoRow(userInfoPanel, "Role:", settingsUser.getRole());
            addUserInfoRow(userInfoPanel, "Email:", settingsUser.getEmail());
            addUserInfoRow(userInfoPanel, "Phone:", settingsUser.getPhone());
            
            if (settingsUser instanceof Staff) {
                addUserInfoRow(userInfoPanel, "Resident ID:", String.valueOf(((Staff) settingsUser).getResidentID()));
            } else if (settingsUser instanceof ResidentUser) {
                addUserInfoRow(userInfoPanel, "Resident ID:", String.valueOf(((ResidentUser) settingsUser).getResidentID()));
            }
            
            addUserInfoRow(userInfoPanel, "Status:", settingsUser.isActive() ? "Active" : "Inactive");
            
            userCard.add(userInfoPanel, BorderLayout.CENTER);
            
            // Action buttons
            JPanel actionsPanel = new JPanel(new GridLayout(1, 2, 15, 0));
            actionsPanel.setBackground(Color.WHITE);
            actionsPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
            
            StyledButton changePassBtn = new StyledButton("Change Password", 
                BarangayColors.PRIMARY_BLUE, Color.WHITE);
            changePassBtn.setPreferredSize(new Dimension(200, 35));
            changePassBtn.addActionListener(e -> changePassword());
            
            StyledButton viewLogsBtn = new StyledButton("View Login History", 
                BarangayColors.BUTTON_BLACK, Color.WHITE);
            viewLogsBtn.setPreferredSize(new Dimension(200, 35));
            viewLogsBtn.addActionListener(e -> viewLoginHistory());
            
            actionsPanel.add(changePassBtn);
            actionsPanel.add(viewLogsBtn);
            
            mainPanel.add(titleLabel, BorderLayout.NORTH);
            mainPanel.add(userCard, BorderLayout.CENTER);
            mainPanel.add(actionsPanel, BorderLayout.SOUTH);
            
            add(mainPanel, BorderLayout.CENTER);
        }
        
        // Helper method to add user info row
        private void addUserInfoRow(JPanel panel, String label, String value) {
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(BarangayColors.TEXT_COLOR);
            panel.add(lbl);
            
            JTextField field = new JTextField(value != null ? value : "");
            field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            field.setEditable(false);
            field.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            field.setBackground(BarangayColors.LIGHT_BACKGROUND);
            panel.add(field);
        }
        
        // Method to change password
        private void changePassword() {
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(Color.WHITE);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(3, 5, 3, 5);
            
            // Current password
            gbc.gridx = 0; gbc.gridy = 0;
            panel.add(new JLabel("Current Password:"), gbc);
            gbc.gridx = 1;
            JPasswordField currentPass = new StyledPasswordField(15);
            currentPass.putClientProperty("JTextField.placeholderText", "Enter current password");
            panel.add(currentPass, gbc);
            
            // New password
            gbc.gridx = 0; gbc.gridy = 1;
            panel.add(new JLabel("New Password:"), gbc);
            gbc.gridx = 1;
            JPasswordField newPass = new StyledPasswordField(15);
            newPass.putClientProperty("JTextField.placeholderText", "6+ characters");
            panel.add(newPass, gbc);
            
            // Confirm password
            gbc.gridx = 0; gbc.gridy = 2;
            panel.add(new JLabel("Confirm Password:"), gbc);
            gbc.gridx = 1;
            JPasswordField confirmPass = new StyledPasswordField(15);
            confirmPass.putClientProperty("JTextField.placeholderText", "Confirm new password");
            panel.add(confirmPass, gbc);
            
            int result = JOptionPane.showConfirmDialog(this, panel, 
                "Change Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (result == JOptionPane.OK_OPTION) {
                String current = new String(currentPass.getPassword());
                String newP = new String(newPass.getPassword());
                String confirm = new String(confirmPass.getPassword());
                
                // Verify current password
                if (!settingsUser.verifyPassword(current)) {
                    JOptionPane.showMessageDialog(this, 
                        "Current password is incorrect!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Validate new password
                if (newP.length() < 6) {
                    JOptionPane.showMessageDialog(this, 
                        "New password must be at least 6 characters long!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Check password confirmation
                if (!newP.equals(confirm)) {
                    JOptionPane.showMessageDialog(this, 
                        "New passwords don't match!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Update password
                settingsUser.setEncryptedPassword(newP);
                
                // Update in users list
                for (int i = 0; i < allUsers.size(); i++) {
                    if (allUsers.get(i).getUsername().equals(settingsUser.getUsername())) {
                        allUsers.set(i, settingsUser);
                        break;
                    }
                }
                
                // Save to users_secure.dat
                SecureFileHandler.saveUsers(allUsers);
                SecureFileHandler.logActivity(settingsUser.getUsername(), "PASSWORD_CHANGED"); // Log to system_logs.dat
                
                JOptionPane.showMessageDialog(this, 
                    "Password changed successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        
        // Method to view login history from system_logs.dat
        private void viewLoginHistory() {
            List<String> logs;
            
            // Admin can view all logs, others only their own
            if (settingsUser instanceof Admin) {
                logs = SecureFileHandler.getAllLoginHistory();
            } else {
                logs = SecureFileHandler.getLoginHistory(settingsUser.getUsername());
            }
            
            if (logs.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No login history found.", 
                    "Login History", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            JDialog historyDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Login History", true);
            historyDialog.setSize(600, 400);
            historyDialog.setLocationRelativeTo(this);
            
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(Color.WHITE);
            mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            String title = settingsUser instanceof Admin ? 
                "All Users Login History" : "Login History for " + settingsUser.getUsername();
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
            
            // Table for logs
            String[] columns = {"Timestamp", "Username", "Action"};
            DefaultTableModel logModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            // Add logs in reverse chronological order
            for (int i = logs.size() - 1; i >= 0; i--) {
                String log = logs.get(i);
                String[] parts = log.split("\\|");
                if (parts.length >= 3) {
                    logModel.addRow(new Object[]{parts[0], parts[1], parts[2]});
                }
            }
            
            JTable logTable = new StyledTable(logModel);
            logTable.setRowHeight(25);
            logTable.getColumnModel().getColumn(0).setPreferredWidth(150);
            logTable.getColumnModel().getColumn(1).setPreferredWidth(100);
            logTable.getColumnModel().getColumn(2).setPreferredWidth(300);
            JScrollPane scrollPane = new JScrollPane(logTable);
            scrollPane.setBorder(new LineBorder(BarangayColors.BORDER_COLOR, 1));
            
            // Close button
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonPanel.setBackground(Color.WHITE);
            StyledButton closeButton = new StyledButton("Close", 
                BarangayColors.PRIMARY_BLUE, Color.WHITE);
            closeButton.setPreferredSize(new Dimension(100, 30));
            closeButton.addActionListener(e -> historyDialog.dispose());
            buttonPanel.add(closeButton);
            
            mainPanel.add(titleLabel, BorderLayout.NORTH);
            mainPanel.add(scrollPane, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);
            
            historyDialog.add(mainPanel);
            historyDialog.setVisible(true);
        }
    }
