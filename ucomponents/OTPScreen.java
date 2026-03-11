package ucomponents;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.*;

import model.*;
import utils.*;
import data.*;
import app.*;

public class OTPScreen extends JPanel {
        private BarangayResidentsSystem controller;
        private CardLayout cardLayout;   
        private JPanel mainPanel;
        private StyledTextField otpField;          // OTP input field
        private JLabel instructionLabel;            // Instruction label
        private Admin currentAdmin;                  // Current admin for OTP verification
        private JLabel timerDisplayLabel;            // Timer display label
        private Timer otpTimer;                       // Timer for OTP expiry
        private int timeLeft = 300;                   // 5 minutes in seconds
        
        // Constructor
        public OTPScreen() {
            setLayout(new GridBagLayout());
            setBackground(BarangayColors.LIGHT_BACKGROUND);
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            
            JPanel otpPanel = new JPanel();
            otpPanel.setLayout(new BoxLayout(otpPanel, BoxLayout.Y_AXIS));
            otpPanel.setBackground(Color.WHITE);
            otpPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BarangayColors.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(40, 50, 40, 50)
            ));
            
            // Title
            JLabel titleLabel = new JLabel("Two-Factor Authentication");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            // Instruction
            instructionLabel = new JLabel("<html><div style='text-align: center;'>A pop-up window has appeared<br>with your OTP code.<br>Please enter it below.</div></html>");
            instructionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            instructionLabel.setForeground(BarangayColors.TEXT_COLOR);
            instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            instructionLabel.setHorizontalAlignment(SwingConstants.CENTER);
            
            // Timer display
            timerDisplayLabel = new JLabel("Time remaining: 5:00");
            timerDisplayLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            timerDisplayLabel.setForeground(Color.RED);
            timerDisplayLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            // OTP input panel
            JPanel otpInputPanel = new JPanel();
            otpInputPanel.setLayout(new BoxLayout(otpInputPanel, BoxLayout.Y_AXIS));
            otpInputPanel.setBackground(Color.WHITE);
            otpInputPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            JLabel otpInputLabel = new JLabel("Enter 6-digit OTP:");
            otpInputLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            otpInputLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            otpField = new StyledTextField(6);
            otpField.setFont(new Font("Segoe UI", Font.BOLD, 20));
            otpField.setHorizontalAlignment(JTextField.CENTER);
            otpField.setMaximumSize(new Dimension(200, 40));
            otpField.setAlignmentX(Component.CENTER_ALIGNMENT);
            otpField.setDocument(new javax.swing.text.PlainDocument() {
                @Override
                public void insertString(int offs, String str, javax.swing.text.AttributeSet a) 
                        throws javax.swing.text.BadLocationException {
                    if (str == null) return;
                    String filtered = str.replaceAll("[^\\d]", ""); // Allow only digits
                    if (getLength() + filtered.length() <= 6) {
                        super.insertString(offs, filtered, a);
                    }
                }
            });
            
            // Button panel
            JPanel buttonPanel = new JPanel();
            buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
            buttonPanel.setBackground(Color.WHITE);
            
            StyledButton verifyButton = new StyledButton("Verify OTP", 
                BarangayColors.PRIMARY_BLUE, Color.WHITE);
            verifyButton.setPreferredSize(new Dimension(120, 35));
            verifyButton.addActionListener(e -> verifyOTP());
            
            StyledButton resendButton = new StyledButton("Resend OTP", 
                BarangayColors.BUTTON_BLACK, Color.WHITE);
            resendButton.setPreferredSize(new Dimension(120, 35));
            resendButton.addActionListener(e -> resendOTP());
            
            StyledButton backButton = new StyledButton("Back to Login", 
                BarangayColors.BUTTON_BLACK, Color.WHITE);
            backButton.setPreferredSize(new Dimension(150, 35));
            backButton.addActionListener(e -> {
                if (otpTimer != null) otpTimer.stop();
                cardLayout.show(mainPanel, "LOGIN");
            });
            
            buttonPanel.add(verifyButton);
            buttonPanel.add(resendButton);
            buttonPanel.add(backButton);
            
            // Add all components
            otpPanel.add(titleLabel);
            otpPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            otpPanel.add(instructionLabel);
            otpPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            otpPanel.add(timerDisplayLabel);
            otpPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            otpPanel.add(otpInputLabel);
            otpPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            otpPanel.add(otpField);
            otpPanel.add(Box.createRigidArea(new Dimension(0, 30)));
            otpPanel.add(buttonPanel);
            
            add(otpPanel);
        }

        public OTPScreen(BarangayResidentsSystem controller) {
            this.controller = controller;
        }
        
        // Setter for admin
        public void setAdmin(Admin admin) {
            this.currentAdmin = admin;
            otpField.setText("");
            otpField.requestFocus();
            timeLeft = 300;
            timerDisplayLabel.setText("Time remaining: 5:00");
            
            if (otpTimer != null) otpTimer.stop();
            
            // Start timer
            otpTimer = new Timer(1000, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    timeLeft--;
                    int minutes = timeLeft / 60;
                    int seconds = timeLeft % 60;
                    timerDisplayLabel.setText(String.format("Time remaining: %d:%02d", minutes, seconds));
                    
                    if (timeLeft <= 0) {
                        ((Timer)e.getSource()).stop();
                        timerDisplayLabel.setText("OTP Expired!");
                    }
                }
            });
            otpTimer.start();
        }
        
        // Method to resend OTP
        private void resendOTP() {
            if (currentAdmin != null) {
                String newOTP = currentAdmin.generateOTP();
                controller.showOTPPopup(newOTP, currentAdmin);
                timeLeft = 300;
                timerDisplayLabel.setText("Time remaining: 5:00");
                otpField.setText("");
                JOptionPane.showMessageDialog(this, 
                    "A new OTP has been sent!\nCheck the pop-up window.", 
                    "OTP Resent", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        
        // Method to verify OTP
        private void verifyOTP() {
            String otp = otpField.getText().trim();
            if (otp.length() != 6) {
                JOptionPane.showMessageDialog(this, "OTP must be 6 digits!", 
                    "Invalid OTP", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (currentAdmin.verifyOTP(otp)) {
                if (otpTimer != null) otpTimer.stop();
                SecureFileHandler.logActivity(currentAdmin.getUsername(), "OTP_VERIFIED"); // Log to system_logs.dat
                currentAdmin.incrementLoginCount();
                controller.showDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid or expired OTP!", 
                    "Verification Failed", JOptionPane.ERROR_MESSAGE);
                otpField.setText("");
            }
        }
    }