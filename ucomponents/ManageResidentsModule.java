package ucomponents;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.table.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;

import model.*;
import utils.*;
import data.*;

public class ManageResidentsModule extends JPanel {
        private User panelUser;                           // Current user
        private List<Resident> panelResidents;            // Residents list (from master file)
        private List<User> panelUsers;                     // Users list (from master file)
        private List<ArchiveRecord> panelArchive;          // Archive list (from master file)
        private MainDashboard dashboard;                    // Reference to main dashboard
        
        // Filter components
        private JPanel filterPanel;
        private StyledComboBox<String> statusFilter;
        private StyledComboBox<String> sexFilter;
        private StyledComboBox<String> ageGroupFilter;
        private JCheckBox householdHeadCheckBox;
        
        // Table components
        private StyledTable residentTable;
        private DefaultTableModel tableModel;
        private TableRowSorter<DefaultTableModel> sorter;
        private StyledTextField searchField;
        private JLabel recordSummaryLabel;
        private JPanel summaryCardsPanel;
        private JLabel[] summaryCardValues;
        
        // Preview panel
        private JPanel previewPanel;
        private JLabel previewNameLabel;
        private JPanel previewDetailsPanel;
        
        private List<Resident> filteredResidents;
        private Resident selectedResident;
        
        // Constructor
        public ManageResidentsModule(User user, List<Resident> residents, List<User> users, 
                                    List<ArchiveRecord> archive, MainDashboard dashboard) {
            this.panelUser = user;
            this.panelResidents = residents;
            this.panelUsers = users;
            this.panelArchive = archive;
            this.dashboard = dashboard;
            this.filteredResidents = new ArrayList<>(residents);
            this.summaryCardValues = new JLabel[4]; // Changed from 5 to 4 (removed deceased counter)
            
            setLayout(new BorderLayout());
            setBackground(BarangayColors.LIGHT_BACKGROUND);
            
            // Create main panels
            JPanel leftSidebar = createLeftSidebar();
            JPanel centerPanel = createCenterPanel();
            JPanel rightPreview = createRightPreviewPanel();
            
            add(leftSidebar, BorderLayout.WEST);
            add(centerPanel, BorderLayout.CENTER);
            add(rightPreview, BorderLayout.EAST);
            
            loadResidentsData(); // Load data from residents_secure.dat
            updateSummaryCards();
        }
        
        // Method to refresh data from files
        public void refreshData() {
            filteredResidents = new ArrayList<>(panelResidents);
            loadResidentsData();
            updateSummaryCards();
            selectedResident = null;
            updatePreviewPanel();
            clearFilters();
            revalidate();
            repaint();
        }
        
        // Method to create left sidebar with filters and actions
        private JPanel createLeftSidebar() {
            JPanel sidebar = new JPanel();
            sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
            sidebar.setPreferredSize(new Dimension(220, getHeight()));
            sidebar.setBackground(BarangayColors.SIDEBAR_GRAY);
            sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BarangayColors.BORDER_COLOR));
            
            // Filters section
            JLabel titleLabel = new JLabel("FILTERS");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
            
            sidebar.add(titleLabel);
            
            filterPanel = new JPanel();
            filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));
            filterPanel.setBackground(BarangayColors.SIDEBAR_GRAY);
            filterPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));
            
            // Status filter
            JLabel statusLabel = new JLabel("Status:");
            statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            statusLabel.setForeground(BarangayColors.TEXT_COLOR);
            statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            statusFilter = new StyledComboBox<>(new String[]{"All", "Active", "Senior Citizen", "Child", "Adult"});
            statusFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            statusFilter.addActionListener(e -> applyFilters());
            
            // Sex filter
            JLabel sexLabel = new JLabel("Sex:");
            sexLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            sexLabel.setForeground(BarangayColors.TEXT_COLOR);
            sexLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            sexFilter = new StyledComboBox<>(new String[]{"All", "Male", "Female"});
            sexFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            sexFilter.addActionListener(e -> applyFilters());
            
            // Age group filter
            JLabel ageLabel = new JLabel("Age Group:");
            ageLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            ageLabel.setForeground(BarangayColors.TEXT_COLOR);
            ageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            ageGroupFilter = new StyledComboBox<>(new String[]{"All", "0-12", "13-19", "20-35", "36-59", "60+"});
            ageGroupFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            ageGroupFilter.addActionListener(e -> applyFilters());
            
            // Household head checkbox
            householdHeadCheckBox = new JCheckBox("Household Heads Only");
            householdHeadCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            householdHeadCheckBox.setBackground(BarangayColors.SIDEBAR_GRAY);
            householdHeadCheckBox.setForeground(BarangayColors.TEXT_COLOR);
            householdHeadCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
            householdHeadCheckBox.addActionListener(e -> applyFilters());
            
            // Clear filters button
            StyledButton clearFiltersBtn = new StyledButton("Clear Filters", 
                BarangayColors.BUTTON_BLACK, Color.WHITE);
            clearFiltersBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            clearFiltersBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            clearFiltersBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            clearFiltersBtn.addActionListener(e -> clearFilters());
            
            // Add filter components
            filterPanel.add(statusLabel);
            filterPanel.add(Box.createVerticalStrut(3));
            filterPanel.add(statusFilter);
            filterPanel.add(Box.createVerticalStrut(8));
            filterPanel.add(sexLabel);
            filterPanel.add(Box.createVerticalStrut(3));
            filterPanel.add(sexFilter);
            filterPanel.add(Box.createVerticalStrut(8));
            filterPanel.add(ageLabel);
            filterPanel.add(Box.createVerticalStrut(3));
            filterPanel.add(ageGroupFilter);
            filterPanel.add(Box.createVerticalStrut(8));
            filterPanel.add(householdHeadCheckBox);
            filterPanel.add(Box.createVerticalStrut(12));
            filterPanel.add(clearFiltersBtn);
            
            sidebar.add(filterPanel);
            
            // Actions section
            JLabel actionsLabel = new JLabel("ACTIONS");
            actionsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            actionsLabel.setForeground(BarangayColors.ACCENT_ORANGE);
            actionsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            actionsLabel.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
            
            sidebar.add(actionsLabel);
            
            JPanel actionPanel = new JPanel();
            actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
            actionPanel.setBackground(BarangayColors.SIDEBAR_GRAY);
            actionPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));
            
            // Action buttons
            StyledButton addButton = createActionButton("Add Resident", BarangayColors.PRIMARY_BLUE, e -> addResident());
            StyledButton editButton = createActionButton("Edit Resident", BarangayColors.PRIMARY_BLUE, e -> editResident());
            StyledButton deleteButton = createActionButton("Delete", new Color(220, 53, 69), e -> deleteResident());
            
            // Archive actions
            JLabel archiveLabel = new JLabel("ARCHIVE");
            archiveLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            archiveLabel.setForeground(new Color(108, 117, 125));
            archiveLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            archiveLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 2, 0));
            
            StyledButton deceasedButton = createActionButton("Mark Deceased", new Color(108, 117, 125), e -> markAsDeceased());
            StyledButton transferredButton = createActionButton("Mark Transferred", new Color(108, 117, 125), e -> markAsTransferred());
            
            actionPanel.add(addButton);
            actionPanel.add(Box.createVerticalStrut(5));
            actionPanel.add(editButton);
            actionPanel.add(Box.createVerticalStrut(5));
            actionPanel.add(deleteButton);
            actionPanel.add(Box.createVerticalStrut(8));
            actionPanel.add(archiveLabel);
            actionPanel.add(Box.createVerticalStrut(5));
            actionPanel.add(deceasedButton);
            actionPanel.add(Box.createVerticalStrut(5));
            actionPanel.add(transferredButton);
            
            sidebar.add(actionPanel);
            sidebar.add(Box.createVerticalGlue());
            
            return sidebar;
        }
        
        // Helper method to create action button with permission check
        private StyledButton createActionButton(String text, Color bgColor, ActionListener listener) {
            StyledButton button = new StyledButton(text, bgColor, Color.WHITE);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
            button.setFont(new Font("Segoe UI", Font.BOLD, 12));
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.addActionListener(listener);
            
            // Disable if user doesn't have admin access
            if (!panelUser.canAccessAdminPanel()) {
                button.setEnabled(false);
                button.setToolTipText("Only administrators and staff can perform this action");
            }
            
            return button;
        }
        
        // Method to create center panel with table and summary
        private JPanel createCenterPanel() {
            JPanel centerPanel = new JPanel(new BorderLayout());
            centerPanel.setBackground(Color.WHITE);
            centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            // Summary cards
            summaryCardsPanel = new JPanel(new GridLayout(1, 4, 5, 0)); // Changed from 5 to 4 columns
            summaryCardsPanel.setBackground(Color.WHITE);
            summaryCardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
            
            summaryCardsPanel.add(createSummaryCard("Total Residents", "0", new Color(52, 152, 219), 0));
            summaryCardsPanel.add(createSummaryCard("Total Population", "0", new Color(46, 204, 113), 1));
            summaryCardsPanel.add(createSummaryCard("Senior Citizens", "0", new Color(155, 89, 182), 2));
            summaryCardsPanel.add(createSummaryCard("Archived", "0", new Color(149, 165, 166), 3)); // Archived count only, no separate deceased
            
            // Search panel
            JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
            searchPanel.setBackground(Color.WHITE);
            searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
            
            JLabel searchLabel = new JLabel("Search:");
            searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            searchLabel.setForeground(BarangayColors.TEXT_COLOR);
            
            searchField = new StyledTextField(25);
            searchField.putClientProperty("JTextField.placeholderText", "ID, Name, Address, Contact...");
            searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) { searchResidents(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { searchResidents(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { searchResidents(); }
            });
            
            StyledButton searchButton = new StyledButton("Go", 
                BarangayColors.ACCENT_ORANGE, Color.WHITE);
            searchButton.setPreferredSize(new Dimension(50, 30));
            searchButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
            searchButton.addActionListener(e -> searchResidents());
            
            JPanel searchInputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            searchInputPanel.setBackground(Color.WHITE);
            searchInputPanel.add(searchField);
            searchInputPanel.add(searchButton);
            
            searchPanel.add(searchLabel, BorderLayout.WEST);
            searchPanel.add(searchInputPanel, BorderLayout.CENTER);
            
            // Table setup
            String[] columns = {"ID", "Full Name", "Age", "Sex", "Civil Status", "Address", 
                               "Contact", "Household", "Status", "Registered"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            residentTable = new StyledTable(tableModel);
            sorter = new TableRowSorter<>(tableModel);
            residentTable.setRowSorter(sorter);
            residentTable.setRowHeight(26);
            
            // Set column widths
            residentTable.getColumnModel().getColumn(0).setPreferredWidth(60);
            residentTable.getColumnModel().getColumn(1).setPreferredWidth(150);
            residentTable.getColumnModel().getColumn(2).setPreferredWidth(40);
            residentTable.getColumnModel().getColumn(3).setPreferredWidth(60);
            residentTable.getColumnModel().getColumn(4).setPreferredWidth(80);
            residentTable.getColumnModel().getColumn(5).setPreferredWidth(180);
            residentTable.getColumnModel().getColumn(6).setPreferredWidth(90);
            residentTable.getColumnModel().getColumn(7).setPreferredWidth(70);
            residentTable.getColumnModel().getColumn(8).setPreferredWidth(70);
            residentTable.getColumnModel().getColumn(9).setPreferredWidth(80);
            
            // Selection listener
            residentTable.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    int selectedRow = residentTable.getSelectedRow();
                    if (selectedRow != -1) {
                        int modelRow = residentTable.convertRowIndexToModel(selectedRow);
                        String idStr = (String) tableModel.getValueAt(modelRow, 0);
                        int residentID = Integer.parseInt(idStr);
                        selectedResident = findResidentById(residentID);
                        updatePreviewPanel();
                    }
                }
            });
            
            // Context menu
            JPopupMenu contextMenu = new JPopupMenu();
            JMenuItem editItem = new JMenuItem("Edit");
            JMenuItem deleteItem = new JMenuItem("Delete");
            JMenuItem viewItem = new JMenuItem("View Details");
            JMenuItem deceasedItem = new JMenuItem("Mark as Deceased");
            JMenuItem transferredItem = new JMenuItem("Mark as Transferred");
            
            editItem.addActionListener(e -> editResident());
            deleteItem.addActionListener(e -> deleteResident());
            viewItem.addActionListener(e -> viewResidentDetails());
            deceasedItem.addActionListener(e -> markAsDeceased());
            transferredItem.addActionListener(e -> markAsTransferred());
            
            contextMenu.add(editItem);
            contextMenu.add(deleteItem);
            contextMenu.addSeparator();
            contextMenu.add(viewItem);
            contextMenu.addSeparator();
            contextMenu.add(deceasedItem);
            contextMenu.add(transferredItem);
            
            residentTable.addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    if (e.isPopupTrigger()) {
                        int row = residentTable.rowAtPoint(e.getPoint());
                        residentTable.setRowSelectionInterval(row, row);
                        contextMenu.show(residentTable, e.getX(), e.getY());
                    }
                }
                public void mouseReleased(MouseEvent e) {
                    if (e.isPopupTrigger()) {
                        int row = residentTable.rowAtPoint(e.getPoint());
                        residentTable.setRowSelectionInterval(row, row);
                        contextMenu.show(residentTable, e.getX(), e.getY());
                    }
                }
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        viewResidentDetails();
                    }
                }
            });
            
            JScrollPane scrollPane = new JScrollPane(residentTable);
            scrollPane.setBorder(new LineBorder(BarangayColors.BORDER_COLOR, 1));
            scrollPane.getViewport().setBackground(Color.WHITE);
            
            // Bottom panel with record summary
            JPanel bottomPanel = new JPanel(new BorderLayout());
            bottomPanel.setBackground(Color.WHITE);
            bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
            
            recordSummaryLabel = new JLabel("Showing 0 residents");
            recordSummaryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            recordSummaryLabel.setForeground(BarangayColors.TEXT_COLOR);
            
            bottomPanel.add(recordSummaryLabel, BorderLayout.WEST);
            
            // Top container
            JPanel topContainer = new JPanel(new BorderLayout());
            topContainer.setBackground(Color.WHITE);
            topContainer.add(summaryCardsPanel, BorderLayout.NORTH);
            topContainer.add(searchPanel, BorderLayout.SOUTH);
            
            centerPanel.add(topContainer, BorderLayout.NORTH);
            centerPanel.add(scrollPane, BorderLayout.CENTER);
            centerPanel.add(bottomPanel, BorderLayout.SOUTH);
            
            return centerPanel;
        }
        
        // Method to create summary card
        private JPanel createSummaryCard(String title, String value, Color color, int index) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BarangayColors.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
            ));
            
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            titleLabel.setForeground(Color.GRAY);
            
            summaryCardValues[index] = new JLabel(value);
            summaryCardValues[index].setFont(new Font("Segoe UI", Font.BOLD, 16));
            summaryCardValues[index].setForeground(color);
            
            card.add(titleLabel, BorderLayout.NORTH);
            card.add(summaryCardValues[index], BorderLayout.CENTER);
            
            return card;
        }
        
        // Method to create right preview panel
        private JPanel createRightPreviewPanel() {
            previewPanel = new JPanel(new BorderLayout());
            previewPanel.setPreferredSize(new Dimension(280, getHeight()));
            previewPanel.setBackground(Color.WHITE);
            previewPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, BarangayColors.BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));
            
            JLabel titleLabel = new JLabel("DETAILS");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            titleLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BarangayColors.BORDER_COLOR));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
            
            previewNameLabel = new JLabel("Select a resident");
            previewNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            previewNameLabel.setForeground(BarangayColors.TEXT_COLOR);
            previewNameLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
            
            previewDetailsPanel = new JPanel();
            previewDetailsPanel.setLayout(new BoxLayout(previewDetailsPanel, BoxLayout.Y_AXIS));
            previewDetailsPanel.setBackground(Color.WHITE);
            
            JScrollPane scrollPane = new JScrollPane(previewDetailsPanel);
            scrollPane.setBorder(null);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            
            previewPanel.add(titleLabel, BorderLayout.NORTH);
            previewPanel.add(previewNameLabel, BorderLayout.CENTER);
            previewPanel.add(scrollPane, BorderLayout.SOUTH);
            
            return previewPanel;
        }
        
        // Method to update preview panel with selected resident
        private void updatePreviewPanel() {
            previewDetailsPanel.removeAll();
            
            if (selectedResident == null) {
                previewNameLabel.setText("Select a resident");
                JLabel emptyLabel = new JLabel("No resident selected");
                emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
                emptyLabel.setForeground(Color.GRAY);
                emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                previewDetailsPanel.add(emptyLabel);
            } else {
                previewNameLabel.setText(selectedResident.getFullName());
                
                // Personal section
                addPreviewSection("PERSONAL");
                addPreviewDetail("ID:", String.format("%06d", selectedResident.getResidentID()));
                addPreviewDetail("Age:", String.valueOf(selectedResident.getAge()));
                addPreviewDetail("Birthday:", selectedResident.getBirthday());
                addPreviewDetail("Sex:", selectedResident.getSex());
                addPreviewDetail("Status:", selectedResident.getMaritalStatus());
                
                // Contact section
                addPreviewSection("CONTACT");
                addPreviewDetail("Address:", selectedResident.getAddress());
                addPreviewDetail("Contact:", selectedResident.getContactNumber());
                addPreviewDetail("Occupation:", selectedResident.getOccupation());
                
                // Household section
                addPreviewSection("HOUSEHOLD");
                addPreviewDetail("Position:", selectedResident.getPosition());
                addPreviewDetail("Head:", selectedResident.isHouseholdHead() ? "Yes" : 
                    "ID: " + String.format("%06d", selectedResident.getHouseholdHeadID()));
                addPreviewDetail("Size:", String.valueOf(selectedResident.getHouseholdSize()));
                
                // Other occupants section
                addPreviewSection("OTHER OCCUPANTS");
                if (selectedResident.getHouseholdMembers().isEmpty()) {
                    addPreviewDetail("Members:", "None");
                } else {
                    for (int i = 0; i < selectedResident.getHouseholdMembers().size(); i++) {
                        HouseholdMember member = selectedResident.getHouseholdMembers().get(i);
                        addPreviewDetail("Member " + (i + 1) + ":", 
                            member.getFullName() + " (Age: " + member.getAge() + ", " + 
                            member.getSex() + ", " + member.getRelationship() + ")");
                    }
                }
                
                // System section
                addPreviewSection("SYSTEM");
                addPreviewDetail("Status:", selectedResident.getStatus().toString());
                addPreviewDetail("Registered:", DateUtils.formatDisplay(selectedResident.getCreatedAt().toLocalDate()));
            }
            
            previewDetailsPanel.revalidate();
            previewDetailsPanel.repaint();
        }
        
        // Helper method to add section header to preview
        private void addPreviewSection(String title) {
            JLabel sectionLabel = new JLabel(title);
            sectionLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
            sectionLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            sectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            sectionLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 3, 0));
            previewDetailsPanel.add(sectionLabel);
        }
        
        // Helper method to add detail row to preview
        private void addPreviewDetail(String label, String value) {
            JPanel detailPanel = new JPanel(new BorderLayout(5, 0));
            detailPanel.setBackground(Color.WHITE);
            detailPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            detailPanel.setBorder(BorderFactory.createEmptyBorder(1, 0, 1, 0));
            
            JLabel labelComp = new JLabel(label);
            labelComp.setFont(new Font("Segoe UI", Font.BOLD, 10));
            labelComp.setForeground(Color.GRAY);
            labelComp.setPreferredSize(new Dimension(70, 18));
            
            JLabel valueComp = new JLabel(value != null ? value : "");
            valueComp.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            valueComp.setForeground(BarangayColors.TEXT_COLOR);
            
            detailPanel.add(labelComp, BorderLayout.WEST);
            detailPanel.add(valueComp, BorderLayout.CENTER);
            
            previewDetailsPanel.add(detailPanel);
        }
        
        // Method to load residents data into table
        private void loadResidentsData() {
            tableModel.setRowCount(0);
            
            // If user is RESIDENT, only show their own record
            if (panelUser instanceof ResidentUser) {
                int residentID = ((ResidentUser) panelUser).getResidentID();
                for (Resident resident : filteredResidents) {
                    if (resident.getResidentID() == residentID) {
                        String formattedId = String.format("%06d", resident.getResidentID());
                        String status = resident.getStatus().toString();
                        String dateRegistered = DateUtils.formatDisplay(resident.getCreatedAt().toLocalDate());
                        String householdNo = resident.isHouseholdHead() ? "HEAD" : 
                            String.format("%06d", resident.getHouseholdHeadID());
                        
                        tableModel.addRow(new Object[]{
                            formattedId,
                            resident.getFullName(),
                            resident.getAge(),
                            resident.getSex(),
                            resident.getMaritalStatus(),
                            resident.getAddress(),
                            resident.getContactNumber(),
                            householdNo,
                            status,
                            dateRegistered
                        });
                        break;
                    }
                }
            } else {
                // Admin and Staff see all residents
                for (Resident resident : filteredResidents) {
                    String formattedId = String.format("%06d", resident.getResidentID());
                    String status = resident.getStatus().toString();
                    String dateRegistered = DateUtils.formatDisplay(resident.getCreatedAt().toLocalDate());
                    String householdNo = resident.isHouseholdHead() ? "HEAD" : 
                        String.format("%06d", resident.getHouseholdHeadID());
                    
                    tableModel.addRow(new Object[]{
                        formattedId,
                        resident.getFullName(),
                        resident.getAge(),
                        resident.getSex(),
                        resident.getMaritalStatus(),
                        resident.getAddress(),
                        resident.getContactNumber(),
                        householdNo,
                        status,
                        dateRegistered
                    });
                }
            }
            
            updateRecordSummary();
        }
        
        // Method to update record summary
        private void updateRecordSummary() {
            int total = tableModel.getRowCount();
            recordSummaryLabel.setText(String.format("Showing %d resident(s)", total));
        }
        
        // Method to update summary cards
        private void updateSummaryCards() {
            int totalResidents = 0;
            int totalPopulation = 0;
            int seniors = 0;
            int archived = 0; // For archived count (deceased + transferred)
            
            // Count active residents
            for (Resident r : panelResidents) {
                if (r.getStatus() == Resident.ResidentStatus.ACTIVE) {
                    totalResidents++;
                    totalPopulation += r.getTotalPopulation();
                    if (r.getAge() >= 60) seniors++;
                    
                    for (HouseholdMember member : r.getHouseholdMembers()) {
                        if (member.getAge() >= 60) seniors++;
                    }
                }
            }
            
            // Count archived records
            archived = panelArchive.size();
            
            summaryCardValues[0].setText(String.valueOf(totalResidents));
            summaryCardValues[1].setText(String.valueOf(totalPopulation));
            summaryCardValues[2].setText(String.valueOf(seniors));
            summaryCardValues[3].setText(String.valueOf(archived)); // Archived count only
        }
        
        // Method to apply filters
        private void applyFilters() {
            filteredResidents.clear();
            String status = (String) statusFilter.getSelectedItem();
            String sex = (String) sexFilter.getSelectedItem();
            String ageGroup = (String) ageGroupFilter.getSelectedItem();
            boolean onlyHeads = householdHeadCheckBox.isSelected();
            
            for (Resident r : panelResidents) {
                boolean matches = true;
                
                // Status filter
                if (!status.equals("All")) {
                    if (status.equals("Active") && r.getStatus() != Resident.ResidentStatus.ACTIVE) matches = false;
                    else if (status.equals("Senior Citizen") && (r.getAge() < 60 || r.getStatus() != Resident.ResidentStatus.ACTIVE)) matches = false;
                    else if (status.equals("Child") && (r.getAge() > 12 || r.getStatus() != Resident.ResidentStatus.ACTIVE)) matches = false;
                    else if (status.equals("Adult") && (r.getAge() < 13 || r.getAge() > 59 || r.getStatus() != Resident.ResidentStatus.ACTIVE)) matches = false;
                }
                
                // Sex filter
                if (matches && !sex.equals("All") && !r.getSex().equals(sex)) matches = false;
                
                // Age group filter
                if (matches && !ageGroup.equals("All")) {
                    int age = r.getAge();
                    if (ageGroup.equals("0-12") && (age < 0 || age > 12)) matches = false;
                    else if (ageGroup.equals("13-19") && (age < 13 || age > 19)) matches = false;
                    else if (ageGroup.equals("20-35") && (age < 20 || age > 35)) matches = false;
                    else if (ageGroup.equals("36-59") && (age < 36 || age > 59)) matches = false;
                    else if (ageGroup.equals("60+") && age < 60) matches = false;
                }
                
                // Household head filter
                if (matches && onlyHeads && !r.isHouseholdHead()) matches = false;
                
                if (matches) filteredResidents.add(r);
            }
            
            loadResidentsData();
        }
        
        // Method to clear filters
        private void clearFilters() {
            statusFilter.setSelectedItem("All");
            sexFilter.setSelectedItem("All");
            ageGroupFilter.setSelectedItem("All");
            householdHeadCheckBox.setSelected(false);
            filteredResidents = new ArrayList<>(panelResidents);
            loadResidentsData();
        }
        
        // Method to search residents
        private void searchResidents() {
            String query = searchField.getText().toLowerCase().trim();
            if (query.isEmpty()) {
                sorter.setRowFilter(null);
                updateRecordSummary();
                return;
            }
            
            List<RowFilter<Object, Object>> filters = new ArrayList<>();
            filters.add(RowFilter.regexFilter("(?i)" + query, 0, 1, 5, 6)); // Search in ID, Name, Address, Contact
            
            sorter.setRowFilter(RowFilter.andFilter(filters));
            updateRecordSummary();
        }
        
        // Helper method to find resident by ID
        private Resident findResidentById(int id) {
            for (Resident r : panelResidents) {
                if (r.getResidentID() == id) return r;
            }
            return null;
        }
        
        // Method to add new resident
        private void addResident() {
            if (!panelUser.canAccessAdminPanel()) {
                showAccessDenied();
                return;
            }
            
            AddEditResidentDialog dialog = new AddEditResidentDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this), null, panelResidents);
            if (dialog.showDialog()) {
                Resident newResident = dialog.getResident();
                panelResidents.add(newResident);
                SecureFileHandler.incrementResidentId(); // Increment ID counter and save to id_counter.dat
                SecureFileHandler.saveResidents(panelResidents); // Save to residents_secure.dat
                SecureFileHandler.logActivity(panelUser.getUsername(), 
                    "RESIDENT_ADDED: " + String.format("%06d", newResident.getResidentID())); // Log to system_logs.dat
                
                refreshData();
                dashboard.refreshAllData();
                
                showSuccess("Resident added successfully!");
            }
        }
        
        // Method to edit resident
        private void editResident() {
            if (!panelUser.canAccessAdminPanel()) {
                showAccessDenied();
                return;
            }
            
            if (selectedResident == null) {
                showNoSelection();
                return;
            }
            
            AddEditResidentDialog dialog = new AddEditResidentDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this), selectedResident, panelResidents);
            if (dialog.showDialog()) {
                SecureFileHandler.saveResidents(panelResidents); // Save to residents_secure.dat
                SecureFileHandler.logActivity(panelUser.getUsername(), 
                    "RESIDENT_UPDATED: " + String.format("%06d", selectedResident.getResidentID())); // Log to system_logs.dat
                
                refreshData();
                dashboard.refreshAllData();
                
                showSuccess("Resident updated successfully!");
            }
        }
        
        // Method to delete resident
        private void deleteResident() {
            if (!panelUser.canAccessAdminPanel()) {
                showAccessDenied();
                return;
            }
            
            if (selectedResident == null) {
                showNoSelection();
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "<html>Are you sure you want to delete:<br><b>" + selectedResident.getFullName() + 
                "</b> (ID: " + String.format("%06d", selectedResident.getResidentID()) + ")?<br><br>" +
                "This action cannot be undone!</html>",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                panelResidents.remove(selectedResident);
                SecureFileHandler.saveResidents(panelResidents); // Save to residents_secure.dat
                SecureFileHandler.logActivity(panelUser.getUsername(), 
                    "RESIDENT_DELETED: " + String.format("%06d", selectedResident.getResidentID())); // Log to system_logs.dat
                
                refreshData();
                dashboard.refreshAllData();
                
                showSuccess("Resident deleted successfully!");
            }
        }
        
        // Method to mark resident as deceased (moves to archive)
        private void markAsDeceased() {
            if (!panelUser.canAccessAdminPanel()) {
                showAccessDenied();
                return;
            }
            
            if (selectedResident == null) {
                showNoSelection();
                return;
            }
            
            if (selectedResident.getStatus() == Resident.ResidentStatus.DECEASED) {
                JOptionPane.showMessageDialog(this, 
                    "This resident is already marked as deceased!", 
                    "Already Deceased", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "<html>Are you sure you want to mark:<br><b>" + selectedResident.getFullName() + 
                "</b> (ID: " + String.format("%06d", selectedResident.getResidentID()) + ")<br>as DECEASED?<br><br>" +
                "This will archive their record.</html>",
                "Mark as Deceased",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                selectedResident.setStatus(Resident.ResidentStatus.DECEASED);
                ArchiveRecord record = new ArchiveRecord(selectedResident, "DECEASED");
                panelArchive.add(record);
                panelResidents.remove(selectedResident);
                
                // Save to files
                SecureFileHandler.saveResidents(panelResidents); // Save to residents_secure.dat
                SecureFileHandler.saveArchive(panelArchive);     // Save to archive_records.dat
                SecureFileHandler.logActivity(panelUser.getUsername(), 
                    "RESIDENT_DECEASED: " + String.format("%06d", selectedResident.getResidentID())); // Log to system_logs.dat
                
                refreshData();
                dashboard.refreshAllData();
                
                showSuccess("Resident marked as deceased and archived.");
            }
        }
        
        // Method to mark resident as transferred (moves to archive)
        private void markAsTransferred() {
            if (!panelUser.canAccessAdminPanel()) {
                showAccessDenied();
                return;
            }
            
            if (selectedResident == null) {
                showNoSelection();
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "<html>Are you sure you want to mark:<br><b>" + selectedResident.getFullName() + 
                "</b> (ID: " + String.format("%06d", selectedResident.getResidentID()) + ")<br>as TRANSFERRED?<br><br>" +
                "This will archive their record.</html>",
                "Mark as Transferred",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                selectedResident.setStatus(Resident.ResidentStatus.TRANSFERRED);
                ArchiveRecord record = new ArchiveRecord(selectedResident, "TRANSFERRED");
                panelArchive.add(record);
                panelResidents.remove(selectedResident);
                
                // Save to files
                SecureFileHandler.saveResidents(panelResidents); // Save to residents_secure.dat
                SecureFileHandler.saveArchive(panelArchive);     // Save to archive_records.dat
                SecureFileHandler.logActivity(panelUser.getUsername(), 
                    "RESIDENT_TRANSFERRED: " + String.format("%06d", selectedResident.getResidentID())); // Log to system_logs.dat
                
                refreshData();
                dashboard.refreshAllData();
                
                showSuccess("Resident marked as transferred and archived.");
            }
        }
        
        // Method to view resident details
        private void viewResidentDetails() {
            if (selectedResident == null) {
                showNoSelection();
                return;
            }
            
            ResidentDetailsDialog dialog = new ResidentDetailsDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this), selectedResident);
            dialog.setVisible(true);
        }
        
        // Helper methods for messages
        private void showAccessDenied() {
            JOptionPane.showMessageDialog(this, 
                "You don't have permission to perform this action.", 
                "Access Denied", JOptionPane.WARNING_MESSAGE);
        }
        
        private void showNoSelection() {
            JOptionPane.showMessageDialog(this, 
                "Please select a resident first.", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
        }
        
        private void showSuccess(String message) {
            JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
