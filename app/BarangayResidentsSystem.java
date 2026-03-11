package app;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import java.awt.event.*;

import ucomponents.*;
import model.*;
import data.*;
import utils.*;


public class BarangayResidentsSystem {
    // Encapsulation: private fields
    private JFrame frame;                           // Main application window
    private JPanel mainPanel;                        // Main container panel
    private CardLayout cardLayout;    
    private List<Resident> residents;
    private List<User> users;
    private List<ArchiveRecord> archive; 
    private MainDashboard dashboard;   
    private User currentUser;
    private LoginPanel loginPanel;                     // Login screen panel
    private OTPScreen otpScreen;                       // OTP verification screen
    
    // Constructor
    public BarangayResidentsSystem() {
        initializeData();   // Load data from files
        initializeUI();     // Setup user interface
    }
    
    // Method to initialize data from files
    private void initializeData() {
        residents = SecureFileHandler.loadResidents();   // Load from residents_secure.dat (master file)
        users = SecureFileHandler.loadUsers();           // Load from users_secure.dat (master file)
        archive = SecureFileHandler.loadArchive();       // Load from archive_records.dat (master file)
    }
    
    // Method to initialize user interface
    private void initializeUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        frame = new JFrame("Barangay Residents Record System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1400, 800);
        frame.setLocationRelativeTo(null);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(BarangayColors.LIGHT_BACKGROUND);
        
        loginPanel = new LoginPanel(this);
        otpScreen = new OTPScreen(this);
        
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(otpScreen, "OTP");
        
        frame.add(mainPanel);
        frame.setVisible(true);
    }
    public static void main(String[] args) {
        // Run on Event Dispatch Thread for thread safety
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new BarangayResidentsSystem();
        });
}

    public List<User> getUsers() { return users; }
    public List<Resident> getResidents() { return residents; }
    public List<ArchiveRecord> getArchive() { return archive; }
    public OTPScreen getOtpScreen() { return otpScreen; }
    public void setCurrentUser(User user) { this.currentUser = user; }
    public User getCurrentUser() { return currentUser; }
    public void showScreen(String screenName) { cardLayout.show(mainPanel, screenName); }

    public void showOTPPopup(String otp, Admin admin) {
        JDialog otpPopup = new JDialog(frame, "OTP Verification", true);
        otpPopup.setSize(450, 400);
        otpPopup.setLocationRelativeTo(frame);
        otpPopup.setResizable(false);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 20, 25));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);
        
        // Title
        JLabel titleLabel = new JLabel("Two-Factor Authentication", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
        gbc.insets = new Insets(0, 10, 15, 10);
        mainPanel.add(titleLabel, gbc);
        
        // Instruction
        JLabel messageLabel = new JLabel("<html><center>Please enter the following OTP<br>to complete your login</center></html>", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        messageLabel.setForeground(Color.DARK_GRAY);
        gbc.insets = new Insets(0, 10, 20, 10);
        mainPanel.add(messageLabel, gbc);
        
        // OTP display panel
        JPanel otpPanel = new JPanel(new BorderLayout());
        otpPanel.setBackground(new Color(245, 247, 250));
        otpPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BarangayColors.PRIMARY_BLUE, 2, true),
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));
        
        JLabel otpLabel = new JLabel(otp, SwingConstants.CENTER);
        otpLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        otpLabel.setForeground(BarangayColors.PRIMARY_BLUE);
        otpPanel.add(otpLabel, BorderLayout.CENTER);
        
        gbc.insets = new Insets(0, 10, 15, 10);
        mainPanel.add(otpPanel, gbc);
        
        // Timer display
        JPanel timerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        timerPanel.setBackground(Color.WHITE);
        
        JLabel timerLabel = new JLabel("Valid for 5:00 minutes", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        timerLabel.setForeground(new Color(220, 53, 69));
        
        timerPanel.add(timerLabel);
        
        gbc.insets = new Insets(0, 10, 20, 10);
        mainPanel.add(timerPanel, gbc);
        
        // OK button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton okButton = new JButton("OK");
        okButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        okButton.setForeground(Color.BLACK);
        okButton.setBackground(BarangayColors.PRIMARY_BLUE);
        okButton.setFocusPainted(false);
        okButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(37, 73, 118), 1, true),
            BorderFactory.createEmptyBorder(10, 25, 10, 25)
        ));
        okButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Mouse hover effect
        okButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                okButton.setBackground(new Color(57, 113, 158));
            }
            public void mouseExited(MouseEvent evt) {
                okButton.setBackground(BarangayColors.PRIMARY_BLUE);
            }
        });
        
        okButton.addActionListener(e -> otpPopup.dispose());
        
        buttonPanel.add(okButton);
        mainPanel.add(buttonPanel, gbc);
        
        // Timer for OTP expiry
        Timer timer = new Timer(1000, new ActionListener() {
            int timeLeft = 300; // 5 minutes in seconds
            
            @Override
            public void actionPerformed(ActionEvent e) {
                timeLeft--;
                int minutes = timeLeft / 60;
                int seconds = timeLeft % 60;
                
                timerLabel.setText(String.format("Valid for %d:%02d minutes", minutes, seconds));
                
                if (timeLeft <= 60) {
                    timerLabel.setForeground(new Color(220, 53, 69));
                }
                
                if (timeLeft <= 0) {
                    ((Timer)e.getSource()).stop();
                    timerLabel.setText("OTP Expired");
                    timerLabel.setForeground(Color.GRAY);
                    otpLabel.setForeground(Color.GRAY);
                    otpLabel.setText("EXPIRED");
                    okButton.setEnabled(false);
                    okButton.setBackground(Color.LIGHT_GRAY);
                }
            }
        });
            timer.start();
        
            otpPopup.add(mainPanel);
            otpPopup.setVisible(true);
        }
    
    // Method to show main dashboard
    public void showDashboard() {
        dashboard = new MainDashboard(currentUser, residents, users, archive);
        mainPanel.add(dashboard, "DASHBOARD");
        cardLayout.show(mainPanel, "DASHBOARD");
        frame.revalidate();
    }

    public JFrame getFrame() {
        return frame;
    }

}
