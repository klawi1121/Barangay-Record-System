package ucomponents;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import javax.swing.border.*;

import app.BarangayResidentsSystem;
import model.*;
import utils.*;
import data.*;

public class LoginPanel extends JPanel {
        private List<User> users;
        private List<Resident> residents;     
        private User currentUser;
        private JFrame frame;
        private OTPScreen otpScreen;
        private CardLayout cardLayout;   
        private JPanel mainPanel;
        private BarangayResidentsSystem controller;
        private StyledTextField usernameField;      // Username input field
        private StyledPasswordField passwordField;  // Password input field
        private StyledComboBox<String> roleComboBox; // Role selection combobox
        
        // Constructor
        public LoginPanel(JFrame frame, List<User> users, List<Resident> residents,
                  CardLayout cardLayout, JPanel mainPanel, OTPScreen otpScreen) {
                    
            this.frame = frame;
            this.users = users;
            this.residents = residents;
            this.cardLayout = cardLayout;
            this.mainPanel = mainPanel;
            this.otpScreen = otpScreen; 

            setLayout(new GridBagLayout());
            setBackground(BarangayColors.LIGHT_BACKGROUND);
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            
            // Main login card panel
            JPanel cardPanel = new JPanel(new GridBagLayout());
            cardPanel.setBackground(Color.WHITE);
            cardPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BarangayColors.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
            ));
            
            // Title panel
            JPanel titlePanel = new JPanel(new BorderLayout());
            titlePanel.setBackground(Color.WHITE);
            JLabel titleLabel = new JLabel("Barangay Records System");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
            
            JLabel subtitleLabel = new JLabel("Local Government Information System");
            subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            subtitleLabel.setForeground(BarangayColors.TEXT_COLOR);
            subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
            
            titlePanel.add(titleLabel, BorderLayout.NORTH);
            titlePanel.add(subtitleLabel, BorderLayout.SOUTH);
            
            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            gbc.insets = new Insets(0, 0, 30, 0);
            cardPanel.add(titlePanel, gbc);
            
            gbc.gridwidth = 1;
            gbc.insets = new Insets(5, 5, 5, 5);
            
            // Username field
            gbc.gridy = 1; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
            JLabel userLabel = new JLabel("Username:");
            userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            cardPanel.add(userLabel, gbc);
            
            gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
            usernameField = new StyledTextField(20);
            usernameField.putClientProperty("JTextField.placeholderText", "Enter username");
            cardPanel.add(usernameField, gbc);
            
            // Password field
            gbc.gridy = 2; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
            JLabel passLabel = new JLabel("Password:");
            passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            cardPanel.add(passLabel, gbc);
            
            gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
            passwordField = new StyledPasswordField(20);
            passwordField.putClientProperty("JTextField.placeholderText", "Enter password");
            cardPanel.add(passwordField, gbc);
            
            // Role combobox
            gbc.gridy = 3; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
            JLabel roleLabel = new JLabel("Role:");
            roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            cardPanel.add(roleLabel, gbc);
            
            gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
            roleComboBox = new StyledComboBox<>(new String[]{"ADMIN", "STAFF", "RESIDENT"});
            cardPanel.add(roleComboBox, gbc);
            
            // Login button
            gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            gbc.insets = new Insets(20, 0, 10, 0);
            StyledButton loginButton = new StyledButton("Login", 
                BarangayColors.PRIMARY_BLUE, Color.WHITE);
            loginButton.setPreferredSize(new Dimension(200, 40));
            loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            loginButton.addActionListener(e -> attemptLogin()); // Login action
            cardPanel.add(loginButton, gbc);
            
            // Create account button
            gbc.gridy = 5;
            gbc.insets = new Insets(10, 0, 0, 0);
            StyledButton createAccountButton = new StyledButton("Create New Account", 
                BarangayColors.BUTTON_BLACK, Color.WHITE);
            createAccountButton.setPreferredSize(new Dimension(200, 40));
            createAccountButton.addActionListener(e -> showCreateAccountDialog()); // Create account action
            cardPanel.add(createAccountButton, gbc);
            
            add(cardPanel);
        }

        public LoginPanel(BarangayResidentsSystem controller){
            this.controller = controller;

            setLayout(new GridBagLayout());
            setBackground(BarangayColors.LIGHT_BACKGROUND);
        }

        public LoginPanel(){}
        
        // Method to attempt login
        private void attemptLogin() {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = (String) roleComboBox.getSelectedItem();
            
            // Validation
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields!", 
                    "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Check credentials against users list (from users_secure.dat)
            for (User user : users) {
                if (user.getUsername().equals(username) && 
                    user.getRole().equals(role) && 
                    user.isActive() &&
                    user.verifyPassword(password)) {
                    
                    currentUser = user;
                    SecureFileHandler.logActivity(username, "LOGIN_ATTEMPT_SUCCESS"); // Log to system_logs.dat
                    
                    // Check if OTP required for admin
                    if (user instanceof Admin && ((Admin) user).requiresOTP()) {
                        String otp = ((Admin) user).generateOTP();
                        controller.showOTPPopup(otp, (Admin) user);
                        controller.getOtpScreen().setAdmin((Admin) user);
                        controller.showScreen( "OTP");
                    } else {
                        if (user instanceof Admin) {
                            ((Admin) user).incrementLoginCount();
                        }
                        controller.setCurrentUser(user);
                        controller.showDashboard();
                    }
                    return;
                }
            }
            
            // Login failed
            JOptionPane.showMessageDialog(this, 
                "Invalid credentials or inactive account!", 
                "Login Failed", JOptionPane.ERROR_MESSAGE);
            SecureFileHandler.logActivity(username, "LOGIN_ATTEMPT_FAILED"); // Log to system_logs.dat
        }
        
        // Method to show create account dialog
        private void showCreateAccountDialog() {
            JDialog dialog = new JDialog(frame, "Create New Account", true);
            dialog.setSize(500, 600);
            dialog.setLocationRelativeTo(frame);
            dialog.getContentPane().setBackground(BarangayColors.LIGHT_BACKGROUND);
            
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(Color.WHITE);
            mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            JLabel titleLabel = new JLabel("Create New Account");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
            
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(Color.WHITE);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(5, 5, 5, 5);
            
            int row = 0;
            
            // Username field
            gbc.gridx = 0; gbc.gridy = row; gbc.anchor = GridBagConstraints.EAST;
            formPanel.add(new JLabel("Username*:"), gbc);
            gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
            StyledTextField newUserField = new StyledTextField(15);
            newUserField.putClientProperty("JTextField.placeholderText", "Enter username");
            formPanel.add(newUserField, gbc);
            row++;
            
            // Password field
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Password*:"), gbc);
            gbc.gridx = 1;
            StyledPasswordField newPassField = new StyledPasswordField(15);
            newPassField.putClientProperty("JTextField.placeholderText", "6+ characters");
            formPanel.add(newPassField, gbc);
            row++;
            
            // Confirm password field
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Confirm Password*:"), gbc);
            gbc.gridx = 1;
            StyledPasswordField confirmPassField = new StyledPasswordField(15);
            confirmPassField.putClientProperty("JTextField.placeholderText", "Confirm password");
            formPanel.add(confirmPassField, gbc);
            row++;
            
            // Email field
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Email*:"), gbc);
            gbc.gridx = 1;
            StyledTextField emailField = new StyledTextField(15);
            emailField.putClientProperty("JTextField.placeholderText", "email@example.com");
            formPanel.add(emailField, gbc);
            row++;
            
            // Phone field
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Phone*:"), gbc);
            gbc.gridx = 1;
            StyledTextField phoneField = new StyledTextField(15);
            phoneField.putClientProperty("JTextField.placeholderText", "09xxxxxxxxx");
            phoneField.setDocument(new PhoneDocument()); // Apply phone number filter
            formPanel.add(phoneField, gbc);
            row++;
            
            // Role combobox
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Role*:"), gbc);
            gbc.gridx = 1;
            StyledComboBox<String> roleBox = new StyledComboBox<>(new String[]{"RESIDENT", "STAFF"});
            formPanel.add(roleBox, gbc);
            row++;
            
            // Resident ID field (must match existing resident)
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Resident ID*:"), gbc);
            gbc.gridx = 1;
            StyledTextField residentIdField = new StyledTextField(15);
            residentIdField.putClientProperty("JTextField.placeholderText", "Enter your Resident ID");
            formPanel.add(residentIdField, gbc);
            row++;
            
            // Button panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            buttonPanel.setBackground(Color.WHITE);
            
            StyledButton createButton = new StyledButton("Create Account", 
                BarangayColors.PRIMARY_BLUE, Color.WHITE);
            createButton.setPreferredSize(new Dimension(140, 35));
            createButton.addActionListener(e -> {
                // Validate inputs
                String password = new String(newPassField.getPassword());
                String confirm = new String(confirmPassField.getPassword());
                String phone = phoneField.getText().trim();
                String residentIdText = residentIdField.getText().trim();
                
                // Check password match
                if (!password.equals(confirm)) {
                    JOptionPane.showMessageDialog(dialog, "Passwords don't match!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Check password length
                if (password.length() < 6) {
                    JOptionPane.showMessageDialog(dialog, "Password must be at least 6 characters long!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String username = newUserField.getText().trim();
                String role = (String) roleBox.getSelectedItem();
                String email = emailField.getText().trim();
                
                // Check required fields
                if (username.isEmpty() || email.isEmpty() || phone.isEmpty() || residentIdText.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill in all required fields (marked with *)!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Validate phone number
                if (!phone.isEmpty() && !isValidPhoneNumber(phone)) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Phone number must start with 09 or +63 and be 11-13 digits total!\n" +
                        "Examples: 09123456789 or +639123456789", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Check if username already exists
                for (User user : controller.getUsers()) {
                    if (user.getUsername().equals(username)) {
                        JOptionPane.showMessageDialog(dialog, "Username already exists!", 
                            "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                
                try {
                    int residentID = Integer.parseInt(residentIdText);
                    Resident matchingResident = null;
                    
                    // Check if resident ID exists in residents list (from residents_secure.dat)
                    for (Resident r : controller.getResidents()) {
                        if (r.getResidentID() == residentID) {
                            matchingResident = r;
                            break;
                        }
                    }
                    
                    if (matchingResident == null) {
                        JOptionPane.showMessageDialog(dialog, 
                            "Resident ID not found in records! All users must be registered residents first.", 
                            "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    // Create appropriate user type
                    User newUser;
                    if ("STAFF".equals(role)) {
                        newUser = new Staff(username, password, email, phone, residentID);
                    } else {
                        newUser = new ResidentUser(username, password, email, phone, residentID);
                    }
                    
                    // Add user and save to users_secure.dat
                    users.add(newUser);
                    SecureFileHandler.saveUsers(users); // Save to master file
                    SecureFileHandler.logActivity(username, "ACCOUNT_CREATED"); // Log to transaction file
                    JOptionPane.showMessageDialog(dialog, "Account created successfully!\nYou can now login.", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Resident ID must be a valid number!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            StyledButton cancelButton = new StyledButton("Cancel", 
                BarangayColors.BUTTON_BLACK, Color.WHITE);
            cancelButton.setPreferredSize(new Dimension(100, 35));
            cancelButton.addActionListener(e -> dialog.dispose());
            
            buttonPanel.add(createButton);
            buttonPanel.add(cancelButton);
            
            JScrollPane scrollPane = new JScrollPane(formPanel);
            scrollPane.setBorder(null);
            
            mainPanel.add(titleLabel, BorderLayout.NORTH);
            mainPanel.add(scrollPane, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);
            
            dialog.add(mainPanel);
            dialog.setVisible(true);
        }
        
        // Helper method to validate phone number format
        private boolean isValidPhoneNumber(String phone) {
            if (phone == null || phone.trim().isEmpty()) return false;
            phone = phone.trim().replaceAll("[\\s-]", "");
            if (phone.matches("^09\\d{9}$")) return true; // Philippine mobile format
            if (phone.matches("^\\+63\\d{10}$")) return true; // International format
            return false;
        }
    }