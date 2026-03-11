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

import model.*;
import utils.*;
import data.*;

public class MainDashboard extends JPanel {
        private User dashboardUser;               
        private List<Resident> dashboardResidents;          // Residents list (from master file)
        private List<User> dashboardUsers;                  // Users list (from master file)
        private List<ArchiveRecord> dashboardArchive;       // Archive list (from master file)
        private CardLayout contentLayout;                   // Layout for content panels
        private JPanel contentPanel;                         // Container for content panels
        private Map<String, JButton> sidebarButtons;        // Sidebar buttons for navigation
        
        // Constructor
        public MainDashboard(User user, List<Resident> residents, List<User> users, List<ArchiveRecord> archive) {
            this.dashboardUser = user;
            this.dashboardResidents = residents;
            this.dashboardUsers = users;
            this.dashboardArchive = archive;
            this.sidebarButtons = new HashMap<>();
            
            setLayout(new BorderLayout());
            setBackground(BarangayColors.LIGHT_BACKGROUND);
            
            // Create header and sidebar
            JPanel headerPanel = createHeader();
            JPanel sidebar = createSidebar();
            
            contentLayout = new CardLayout();
            contentPanel = new JPanel(contentLayout);
            contentPanel.setBackground(Color.WHITE);
            
            // Initialize content panels
            initializeContentPanels();
            
            add(headerPanel, BorderLayout.NORTH);
            add(sidebar, BorderLayout.WEST);
            add(contentPanel, BorderLayout.CENTER);
        }
        
        // Method to create header panel
        private JPanel createHeader() {
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(BarangayColors.HEADER_BLUE);
            headerPanel.setPreferredSize(new Dimension(getWidth(), 60));
            headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
            
            // Left side with logo and title
            JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            leftPanel.setOpaque(false);
            
            JLabel logoLabel = new JLabel(" ");
            logoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
            
            JPanel titlePanel = new JPanel(new GridLayout(2, 1));
            titlePanel.setOpaque(false);
            
            JLabel titleLabel = new JLabel("Barangay Records System");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            titleLabel.setForeground(Color.WHITE);
            
            JLabel barangayLabel = new JLabel("Local Government Unit");
            barangayLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            barangayLabel.setForeground(new Color(220, 220, 220));
            
            titlePanel.add(titleLabel);
            titlePanel.add(barangayLabel);
            
            leftPanel.add(logoLabel);
            leftPanel.add(Box.createHorizontalStrut(10));
            leftPanel.add(titlePanel);
            
            // Right side with user info
            JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            rightPanel.setOpaque(false);
            
            JPanel userInfoPanel = new JPanel(new GridLayout(2, 1));
            userInfoPanel.setOpaque(false);
            
            JLabel userLabel = new JLabel(dashboardUser.getUsername());
            userLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            userLabel.setForeground(Color.WHITE);
            
            JLabel roleLabel = new JLabel(dashboardUser.getRole());
            roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            roleLabel.setForeground(new Color(220, 220, 220));
            
            userInfoPanel.add(userLabel);
            userInfoPanel.add(roleLabel);
            
            rightPanel.add(userInfoPanel);
            
            headerPanel.add(leftPanel, BorderLayout.WEST);
            headerPanel.add(rightPanel, BorderLayout.EAST);
            
            return headerPanel;
        }
        
        // Method to create sidebar
        private JPanel createSidebar() {
            JPanel sidebar = new JPanel();
            sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
            sidebar.setPreferredSize(new Dimension(220, getHeight()));
            sidebar.setBackground(BarangayColors.SIDEBAR_GRAY);
            sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BarangayColors.BORDER_COLOR));
            
            sidebar.add(Box.createVerticalStrut(15));
            
            // Menu buttons
            createMenuButton(sidebar, "Manage Residents", "manage_residents", BarangayColors.PRIMARY_BLUE);
            createMenuButton(sidebar, "Archive Residents", "archive", new Color(108, 117, 125));
            createMenuButton(sidebar, "Reports", "reports", BarangayColors.PRIMARY_BLUE);
            
            // User management only for users with permission
            if (dashboardUser.canManageUsers()) {
                createMenuButton(sidebar, "User Management", "user_management", BarangayColors.PRIMARY_BLUE);
            }
            
            createMenuButton(sidebar, "Account Settings", "account_settings", BarangayColors.PRIMARY_BLUE);
            
            sidebar.add(Box.createVerticalStrut(20));
            
            // Separator
            JSeparator separator = new JSeparator();
            separator.setMaximumSize(new Dimension(180, 1));
            separator.setForeground(BarangayColors.BORDER_COLOR);
            separator.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(separator);
            
            sidebar.add(Box.createVerticalStrut(15));
            
            // Logout button
            JButton logoutButton = new JButton("Logout") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    if (getModel().isPressed()) {
                        g2.setColor(BarangayColors.LOGOUT_HOVER);
                    } else if (getModel().isRollover()) {
                        g2.setColor(BarangayColors.LOGOUT_HOVER);
                    } else {
                        g2.setColor(BarangayColors.LOGOUT_RED);
                    }
                    
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            
            logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            logoutButton.setMaximumSize(new Dimension(200, 40));
            logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
            logoutButton.setForeground(Color.WHITE);
            logoutButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            logoutButton.setHorizontalAlignment(SwingConstants.LEFT);
            logoutButton.setContentAreaFilled(false);
            logoutButton.setOpaque(false);
            
            logoutButton.addActionListener(e -> logout());
            
            sidebar.add(logoutButton);
            sidebar.add(Box.createVerticalStrut(15));
            
            return sidebar;
        }
        
        // Method to create menu button
        private void createMenuButton(JPanel sidebar, String text, String panelName, Color normalColor) {
            JButton menuButton = new JButton(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    if (getModel().isSelected() || getModel().isPressed()) {
                        g2.setColor(normalColor);
                        setForeground(Color.WHITE);
                    } else if (getModel().isRollover()) {
                        g2.setColor(normalColor.brighter());
                        setForeground(Color.WHITE);
                    } else {
                        g2.setColor(Color.WHITE);
                        setForeground(BarangayColors.TEXT_COLOR);
                    }
                    
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            
            menuButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            menuButton.setMaximumSize(new Dimension(200, 40));
            menuButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            menuButton.setForeground(BarangayColors.TEXT_COLOR);
            menuButton.setBackground(Color.WHITE);
            menuButton.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BarangayColors.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
            ));
            menuButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            menuButton.setHorizontalAlignment(SwingConstants.LEFT);
            menuButton.setContentAreaFilled(false);
            menuButton.setOpaque(false);
            
            // Action to switch panels
            menuButton.addActionListener(e -> {
                // Reset all buttons
                for (JButton btn : sidebarButtons.values()) {
                    btn.setBackground(Color.WHITE);
                    btn.setForeground(BarangayColors.TEXT_COLOR);
                    btn.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(BarangayColors.BORDER_COLOR, 1),
                        BorderFactory.createEmptyBorder(10, 20, 10, 20)
                    ));
                }
                
                // Highlight selected button
                menuButton.setBackground(normalColor);
                menuButton.setForeground(Color.WHITE);
                menuButton.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(normalColor, 2),
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
                
                // Show corresponding panel
                contentLayout.show(contentPanel, panelName);
            });
            
            sidebarButtons.put(panelName, menuButton);
            sidebar.add(Box.createVerticalStrut(5));
            sidebar.add(menuButton);
        }
        
        // Method to initialize content panels
        private void initializeContentPanels() {
            contentPanel.add(new ManageResidentsModule(dashboardUser, dashboardResidents, dashboardUsers, dashboardArchive, this), 
                           "manage_residents");
            contentPanel.add(new ArchivePanel(dashboardUser, dashboardArchive, dashboardResidents, this), "archive");
            contentPanel.add(new ReportsPanel(dashboardUser, dashboardResidents, dashboardArchive), "reports");
            
            if (dashboardUser.canManageUsers()) {
                contentPanel.add(new UserManagementPanel(dashboardUser, dashboardUsers), "user_management");
            }
            
            contentPanel.add(new AccountSettingsPanel(dashboardUser, dashboardUsers, dashboardArchive), "account_settings");
            
            // Select first button by default
            JButton firstButton = sidebarButtons.get("manage_residents");
            if (firstButton != null) {
                firstButton.doClick();
            }
        }
        
        // Method to logout
        private void logout() {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to logout?", 
                "Confirm Logout", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                SecureFileHandler.logActivity(dashboardUser.getUsername(), "LOGOUT"); // Log to system_logs.dat
                cardLayout.show(mainPanel, "LOGIN");
                mainPanel.remove(dashboard);
            }
        }
        
        // Method to refresh all data from files
        public void refreshAllData() {
            dashboardResidents.clear();
            dashboardResidents.addAll(SecureFileHandler.loadResidents()); // Reload from residents_secure.dat
            dashboardArchive.clear();
            dashboardArchive.addAll(SecureFileHandler.loadArchive()); // Reload from archive_records.dat
            
            // Refresh current panel if it's the manage residents module
            Component currentPanel = contentPanel.getComponent(0);
            if (currentPanel instanceof ManageResidentsModule) {
                ((ManageResidentsModule) currentPanel).refreshData();
            }
        }
    }
