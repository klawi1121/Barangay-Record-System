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

class AddEditResidentDialog {
        private JDialog dialog;
        private Resident resident;
        private boolean saved;
        private List<Resident> dialogResidents;
        
        // Form fields
        private StyledTextField idField, firstNameField, mInitialField, lastNameField, qualifierField,
                               ageField, birthdayField, medicalConditionField,
                               motherTongueField, addressField, positionField, 
                               contactField, occupationField;
        private StyledComboBox<String> sexComboBox, incomeComboBox, employmentComboBox, 
                                      civilStatusComboBox, religionComboBox;
        private StyledTextField religionOtherField;
        
        // Household members table
        private DefaultTableModel memberTableModel;
        private JTable memberTable;
        private List<HouseholdMember> householdMembers;
        
        // Constructor
        public AddEditResidentDialog(JFrame parent, Resident existingResident, List<Resident> residents) {
            this.resident = existingResident;
            this.saved = false;
            this.dialogResidents = residents;
            this.householdMembers = existingResident != null ? 
                new ArrayList<>(existingResident.getHouseholdMembers()) : new ArrayList<>();
            
            dialog = new JDialog(parent, existingResident == null ? "Add New Resident" : "Edit Resident", true);
            dialog.setSize(700, 850);
            dialog.setLocationRelativeTo(parent);
            dialog.getContentPane().setBackground(BarangayColors.LIGHT_BACKGROUND);
            
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(Color.WHITE);
            mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            JLabel titleLabel = new JLabel(existingResident == null ? 
                "Add New Resident" : "Edit Resident");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(Color.WHITE);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(3, 5, 3, 5);
            
            int row = 0;
            
            // Resident ID field (auto-generated, read-only)
            gbc.gridx = 0; gbc.gridy = row; gbc.anchor = GridBagConstraints.EAST;
            formPanel.add(new JLabel("Resident ID:"), gbc);
            gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
            idField = new StyledTextField(15);
            idField.putClientProperty("JTextField.placeholderText", "Auto-generated");
            if (existingResident != null) {
                idField.setText(String.format("%06d", existingResident.getResidentID()));
                idField.setEditable(false);
                idField.setBackground(BarangayColors.LIGHT_BACKGROUND);
            } else {
                String nextId = SecureFileHandler.getNextResidentIdFormatted(); // Get from id_counter.dat
                idField.setText(nextId);
                idField.setEditable(false);
                idField.setBackground(BarangayColors.LIGHT_BACKGROUND);
            }
            formPanel.add(idField, gbc);
            row++;
            
            // First name
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("First Name*:"), gbc);
            gbc.gridx = 1;
            firstNameField = new StyledTextField(15);
            firstNameField.putClientProperty("JTextField.placeholderText", "Enter first name");
            if (existingResident != null) firstNameField.setText(existingResident.getFirstName());
            formPanel.add(firstNameField, gbc);
            row++;
            
            // Middle initial
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Middle Initial:"), gbc);
            gbc.gridx = 1;
            mInitialField = new StyledTextField(5);
            mInitialField.putClientProperty("JTextField.placeholderText", "M.I.");
            if (existingResident != null) mInitialField.setText(existingResident.getMInitial());
            formPanel.add(mInitialField, gbc);
            row++;
            
            // Last name
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Last Name*:"), gbc);
            gbc.gridx = 1;
            lastNameField = new StyledTextField(15);
            lastNameField.putClientProperty("JTextField.placeholderText", "Enter last name");
            if (existingResident != null) lastNameField.setText(existingResident.getLastName());
            formPanel.add(lastNameField, gbc);
            row++;
            
            // Qualifier (Jr., Sr., etc.)
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Qualifier:"), gbc);
            gbc.gridx = 1;
            qualifierField = new StyledTextField(10);
            qualifierField.putClientProperty("JTextField.placeholderText", "Jr., Sr., III");
            if (existingResident != null) qualifierField.setText(existingResident.getQualifier());
            formPanel.add(qualifierField, gbc);
            row++;
            
            // Birthday
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Birthday*:"), gbc);
            gbc.gridx = 1;
            birthdayField = new StyledTextField(15);
            birthdayField.putClientProperty("JTextField.placeholderText", "MM-DD-YYYY");
            if (existingResident != null) birthdayField.setText(existingResident.getBirthday());
            formPanel.add(birthdayField, gbc);
            row++;
            
            // Age (auto-calculated)
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Age:"), gbc);
            gbc.gridx = 1;
            ageField = new StyledTextField(5);
            ageField.putClientProperty("JTextField.placeholderText", "Auto-calculated");
            ageField.setEditable(false);
            ageField.setBackground(BarangayColors.LIGHT_BACKGROUND);
            if (existingResident != null) ageField.setText(String.valueOf(existingResident.getAge()));
            formPanel.add(ageField, gbc);
            row++;
            
            // Sex
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Sex*:"), gbc);
            gbc.gridx = 1;
            sexComboBox = new StyledComboBox<>(new String[]{"Male", "Female"});
            if (existingResident != null) sexComboBox.setSelectedItem(existingResident.getSex());
            formPanel.add(sexComboBox, gbc);
            row++;
            
            // Position in household
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Position*:"), gbc);
            gbc.gridx = 1;
            positionField = new StyledTextField(15);
            positionField.putClientProperty("JTextField.placeholderText", "Household Head, Spouse, Child");
            if (existingResident != null) {
                positionField.setText(existingResident.getPosition());
            } else {
                positionField.setText("Household Head"); // Default for new residents
            }
            formPanel.add(positionField, gbc);
            row++;
            
            // Civil status
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Civil Status*:"), gbc);
            gbc.gridx = 1;
            String[] civilStatusOptions = {"Single", "Married", "Widowed", "Separated", "Annulled"};
            civilStatusComboBox = new StyledComboBox<>(civilStatusOptions);
            if (existingResident != null) {
                civilStatusComboBox.setSelectedItem(existingResident.getMaritalStatus());
            }
            formPanel.add(civilStatusComboBox, gbc);
            row++;
            
            // Religion with "Other" option
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Religion:"), gbc);
            gbc.gridx = 1;
            
            JPanel religionPanel = new JPanel(new BorderLayout(5, 0));
            religionPanel.setBackground(Color.WHITE);
            
            String[] religionOptions = {"Roman Catholic", "Iglesia ni Cristo", "Islam", 
                                       "Born Again Christian", "Protestant", "Jehovah's Witness", "Other"};
            religionComboBox = new StyledComboBox<>(religionOptions);
            religionComboBox.setPreferredSize(new Dimension(150, 30));
            
            religionOtherField = new StyledTextField(10);
            religionOtherField.putClientProperty("JTextField.placeholderText", "if Other please Specify");
            religionOtherField.setEnabled(false);
            
            // Enable/disable other field based on selection
            religionComboBox.addActionListener(e -> {
                religionOtherField.setEnabled("Other".equals(religionComboBox.getSelectedItem()));
                if (!"Other".equals(religionComboBox.getSelectedItem())) {
                    religionOtherField.setText("");
                }
            });
            
            religionPanel.add(religionComboBox, BorderLayout.WEST);
            religionPanel.add(religionOtherField, BorderLayout.CENTER);
            
            // Set existing religion if editing
            if (existingResident != null) {
                String religion = existingResident.getReligion();
                boolean isOther = true;
                for (String opt : religionOptions) {
                    if (opt.equals(religion)) {
                        religionComboBox.setSelectedItem(religion);
                        isOther = false;
                        break;
                    }
                }
                if (isOther && religion != null && !religion.isEmpty()) {
                    religionComboBox.setSelectedItem("Other");
                    religionOtherField.setText(religion);
                    religionOtherField.setEnabled(true);
                }
            }
            
            formPanel.add(religionPanel, gbc);
            row++;
            
            // Medical condition
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Medical Condition:"), gbc);
            gbc.gridx = 1;
            medicalConditionField = new StyledTextField(20);
            medicalConditionField.putClientProperty("JTextField.placeholderText", "e.g., eczema, lung cancer");
            if (existingResident != null) medicalConditionField.setText(existingResident.getMedicalCondition());
            formPanel.add(medicalConditionField, gbc);
            row++;
            
            // Income bracket
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Income Bracket:"), gbc);
            gbc.gridx = 1;
            String[] incomeOptions = {"Select income level", "Less than ₱20,000", "₱20,000 - ₱40,000", 
                                     "₱40,001 - ₱60,000", "₱60,001 - ₱80,000", "₱80,001 - ₱100,000", 
                                     "More than ₱100,000"};
            incomeComboBox = new StyledComboBox<>(incomeOptions);
            if (existingResident != null) {
                int income = existingResident.getIncomeBracket();
                if (income < 20000) incomeComboBox.setSelectedItem("Less than ₱20,000");
                else if (income <= 40000) incomeComboBox.setSelectedItem("₱20,000 - ₱40,000");
                else if (income <= 60000) incomeComboBox.setSelectedItem("₱40,001 - ₱60,000");
                else if (income <= 80000) incomeComboBox.setSelectedItem("₱60,001 - ₱80,000");
                else if (income <= 100000) incomeComboBox.setSelectedItem("₱80,001 - ₱100,000");
                else if (income > 100000) incomeComboBox.setSelectedItem("More than ₱100,000");
                else incomeComboBox.setSelectedIndex(0);
            }
            formPanel.add(incomeComboBox, gbc);
            row++;
            
            // Mother tongue
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Mother Tongue:"), gbc);
            gbc.gridx = 1;
            motherTongueField = new StyledTextField(15);
            motherTongueField.putClientProperty("JTextField.placeholderText", "e.g., Tagalog, Cebuano");
            if (existingResident != null) motherTongueField.setText(existingResident.getMotherTongue());
            formPanel.add(motherTongueField, gbc);
            row++;
            
            // Employment status
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Employment*:"), gbc);
            gbc.gridx = 1;
            String[] employmentOptions = {"Select employment status", "Employed", "Self-employed", 
                                         "Unemployed", "Student", "Retired", "OFW", "Contractual", 
                                         "Part-time", "Homemaker", "Disabled"};
            employmentComboBox = new StyledComboBox<>(employmentOptions);
            if (existingResident != null) {
                employmentComboBox.setSelectedItem(existingResident.getEmployment());
            }
            formPanel.add(employmentComboBox, gbc);
            row++;
            
            // Occupation
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Occupation:"), gbc);
            gbc.gridx = 1;
            occupationField = new StyledTextField(15);
            occupationField.putClientProperty("JTextField.placeholderText", "e.g., Teacher, Farmer");
            if (existingResident != null) occupationField.setText(existingResident.getOccupation());
            formPanel.add(occupationField, gbc);
            row++;
            
            // Address
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Address*:"), gbc);
            gbc.gridx = 1;
            addressField = new StyledTextField(20);
            addressField.putClientProperty("JTextField.placeholderText", "Street, Barangay, City");
            if (existingResident != null) addressField.setText(existingResident.getAddress());
            formPanel.add(addressField, gbc);
            row++;
            
            // Contact number
            gbc.gridx = 0; gbc.gridy = row;
            formPanel.add(new JLabel("Contact Number*:"), gbc);
            gbc.gridx = 1;
            contactField = new StyledTextField(15);
            contactField.putClientProperty("JTextField.placeholderText", "09xxxxxxxxx");
            contactField.setDocument(new PhoneDocument()); // Phone number filter
            if (existingResident != null) contactField.setText(existingResident.getContactNumber());
            formPanel.add(contactField, gbc);
            row++;
            
            // Household members section (only for household heads)
            if (existingResident == null || existingResident.isHouseholdHead()) {
                gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
                gbc.anchor = GridBagConstraints.CENTER;
                JLabel membersLabel = new JLabel("HOUSEHOLD MEMBERS / OTHER OCCUPANTS");
                membersLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                membersLabel.setForeground(BarangayColors.PRIMARY_BLUE);
                formPanel.add(membersLabel, gbc);
                row++;
                
                // Members table
                gbc.gridy = row; gbc.fill = GridBagConstraints.BOTH;
                gbc.weightx = 1.0; gbc.weighty = 0.3;
                
                String[] memberColumns = {"Last Name", "First Name", "Qualifier", "Age", "Birthday", 
                                          "Civil Status", "Sex", "Relationship"};
                memberTableModel = new DefaultTableModel(memberColumns, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };
                
                memberTable = new JTable(memberTableModel);
                memberTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                memberTable.setRowHeight(22);
                JScrollPane memberScrollPane = new JScrollPane(memberTable);
                memberScrollPane.setPreferredSize(new Dimension(600, 150));
                formPanel.add(memberScrollPane, gbc);
                row++;
                
                // Load existing members
                for (HouseholdMember member : householdMembers) {
                    memberTableModel.addRow(new Object[]{
                        member.getLastName(),
                        member.getFirstName(),
                        member.getQualifier() != null ? member.getQualifier() : "",
                        member.getAge(),
                        member.getBirthday(),
                        member.getCivilStatus(),
                        member.getSex(),
                        member.getRelationship()
                    });
                }
                
                // Member buttons panel
                gbc.gridy = row; gbc.fill = GridBagConstraints.NONE;
                gbc.weightx = 0; gbc.weighty = 0;
                gbc.gridwidth = 2;
                
                JPanel memberButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
                memberButtonPanel.setBackground(Color.WHITE);
                
                StyledButton addMemberButton = new StyledButton("Add Occupant", 
                    BarangayColors.PRIMARY_BLUE, Color.WHITE);
                addMemberButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                addMemberButton.setPreferredSize(new Dimension(100, 28));
                addMemberButton.addActionListener(e -> showAddMemberDialog());
                
                StyledButton removeMemberButton = new StyledButton("Remove", 
                    new Color(220, 53, 69), Color.WHITE);
                removeMemberButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                removeMemberButton.setPreferredSize(new Dimension(100, 28));
                removeMemberButton.addActionListener(e -> removeSelectedMember());
                
                memberButtonPanel.add(addMemberButton);
                memberButtonPanel.add(removeMemberButton);
                formPanel.add(memberButtonPanel, gbc);
                row++;
            }
            
            // Save/Cancel buttons
            gbc.gridy = row; gbc.fill = GridBagConstraints.NONE;
            gbc.insets = new Insets(15, 5, 5, 5);
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
            buttonPanel.setBackground(Color.WHITE);
            
            StyledButton saveButton = new StyledButton("Save Resident", 
                BarangayColors.PRIMARY_BLUE, Color.WHITE);
            saveButton.setPreferredSize(new Dimension(120, 32));
            saveButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
            saveButton.addActionListener(e -> saveResident());
            
            StyledButton cancelButton = new StyledButton("Cancel", 
                BarangayColors.BUTTON_BLACK, Color.WHITE);
            cancelButton.setPreferredSize(new Dimension(100, 32));
            cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            cancelButton.addActionListener(e -> dialog.dispose());
            
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            formPanel.add(buttonPanel, gbc);
            
            JScrollPane mainScrollPane = new JScrollPane(formPanel);
            mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
            mainScrollPane.setBorder(null);
            
            mainPanel.add(titleLabel, BorderLayout.NORTH);
            mainPanel.add(mainScrollPane, BorderLayout.CENTER);
            
            dialog.add(mainPanel);
            
            // Keyboard shortcut: Enter to save
            dialog.getRootPane().registerKeyboardAction(
                e -> saveResident(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
            );
            
            // Birthday field listeners for age calculation
            birthdayField.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    calculateAgeFromBirthday();
                }
            });
            
            birthdayField.addActionListener(e -> calculateAgeFromBirthday());
        }
        
        // Method to calculate age from birthday
        private void calculateAgeFromBirthday() {
            String birthday = birthdayField.getText().trim();
            if (!birthday.isEmpty()) {
                try {
                    LocalDate birthDate = DateUtils.parseDisplay(birthday);
                    LocalDate currentDate = LocalDate.now();
                    int age = Period.between(birthDate, currentDate).getYears();
                    ageField.setText(String.valueOf(age));
                    
                    if (age < 0 || age > 150) {
                        JOptionPane.showMessageDialog(dialog, 
                            "Please enter a valid birth date (age should be between 0 and 150)", 
                            "Invalid Age", JOptionPane.WARNING_MESSAGE);
                        ageField.setText("");
                    }
                } catch (DateTimeParseException ex) {
                    // Invalid date format, ignore
                }
            }
        }
        
        // Method to show add member dialog
        private void showAddMemberDialog() {
            JDialog memberDialog = new JDialog(dialog, "Add Household Member / Occupant", true);
            memberDialog.setSize(500, 500);
            memberDialog.setLocationRelativeTo(dialog);
            memberDialog.getContentPane().setBackground(BarangayColors.LIGHT_BACKGROUND);
            
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(Color.WHITE);
            panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(3, 5, 3, 5);
            
            int row = 0;
            
            // Last name
            gbc.gridx = 0; gbc.gridy = row; gbc.anchor = GridBagConstraints.EAST;
            panel.add(new JLabel("Last Name*:"), gbc);
            gbc.gridx = 1;
            StyledTextField lastNameField = new StyledTextField(12);
            lastNameField.putClientProperty("JTextField.placeholderText", "Enter last name");
            panel.add(lastNameField, gbc);
            row++;
            
            // First name
            gbc.gridx = 0; gbc.gridy = row;
            panel.add(new JLabel("First Name*:"), gbc);
            gbc.gridx = 1;
            StyledTextField firstNameField = new StyledTextField(12);
            firstNameField.putClientProperty("JTextField.placeholderText", "Enter first name");
            panel.add(firstNameField, gbc);
            row++;
            
            // Qualifier
            gbc.gridx = 0; gbc.gridy = row;
            panel.add(new JLabel("Qualifier:"), gbc);
            gbc.gridx = 1;
            StyledTextField qualifierField = new StyledTextField(8);
            qualifierField.putClientProperty("JTextField.placeholderText", "Jr., Sr., III");
            panel.add(qualifierField, gbc);
            row++;
            
            // Sex
            gbc.gridx = 0; gbc.gridy = row;
            panel.add(new JLabel("Sex*:"), gbc);
            gbc.gridx = 1;
            StyledComboBox<String> sexComboBox = new StyledComboBox<>(new String[]{"Male", "Female"});
            panel.add(sexComboBox, gbc);
            row++;
            
            // Relationship to head
            gbc.gridx = 0; gbc.gridy = row;
            panel.add(new JLabel("Relationship*:"), gbc);
            gbc.gridx = 1;
            String[] relationshipOptions = {
                "Son", "Daughter", "Father", "Mother", "Grandfather", "Grandmother",
                "Spouse", "Live-in Partner", "Brother", "Sister", "Grandson", "Granddaughter",
                "Nephew", "Niece", "Uncle", "Aunt", "Cousin", "Maid", "Boarder", "Other"
            };
            StyledComboBox<String> relationshipComboBox = new StyledComboBox<>(relationshipOptions);
            panel.add(relationshipComboBox, gbc);
            row++;
            
            // Birthday
            gbc.gridx = 0; gbc.gridy = row;
            panel.add(new JLabel("Birthday*:"), gbc);
            gbc.gridx = 1;
            StyledTextField birthdayField = new StyledTextField(12);
            birthdayField.putClientProperty("JTextField.placeholderText", "MM-DD-YYYY");
            panel.add(birthdayField, gbc);
            row++;
            
            // Age (auto-calculated)
            gbc.gridx = 0; gbc.gridy = row;
            panel.add(new JLabel("Age:"), gbc);
            gbc.gridx = 1;
            StyledTextField ageField = new StyledTextField(5);
            ageField.putClientProperty("JTextField.placeholderText", "Auto");
            ageField.setEditable(false);
            ageField.setBackground(BarangayColors.LIGHT_BACKGROUND);
            panel.add(ageField, gbc);
            row++;
            
            // Civil status
            gbc.gridx = 0; gbc.gridy = row;
            panel.add(new JLabel("Civil Status*:"), gbc);
            gbc.gridx = 1;
            StyledComboBox<String> civilStatusBox = new StyledComboBox<>(
                new String[]{"Single", "Married", "Widowed", "Separated", "Annulled"});
            panel.add(civilStatusBox, gbc);
            row++;
            
            // Button panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            buttonPanel.setBackground(Color.WHITE);
            
            StyledButton addButton = new StyledButton("Add", 
                BarangayColors.PRIMARY_BLUE, Color.WHITE);
            addButton.setPreferredSize(new Dimension(100, 30));
            addButton.addActionListener(e -> {
                // Validate inputs
                String lastName = lastNameField.getText().trim();
                String firstName = firstNameField.getText().trim();
                String qualifier = qualifierField.getText().trim();
                String sex = (String) sexComboBox.getSelectedItem();
                String relationship = (String) relationshipComboBox.getSelectedItem();
                String birthday = birthdayField.getText().trim();
                String civilStatus = (String) civilStatusBox.getSelectedItem();
                
                if (lastName.isEmpty() || firstName.isEmpty() || birthday.isEmpty()) {
                    JOptionPane.showMessageDialog(memberDialog, 
                        "Please fill in all required fields!", 
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                try {
                    // Calculate age
                    LocalDate birthDate = DateUtils.parseDisplay(birthday);
                    LocalDate currentDate = LocalDate.now();
                    int age = Period.between(birthDate, currentDate).getYears();
                    
                    if (age < 0 || age > 150) {
                        JOptionPane.showMessageDialog(memberDialog, 
                            "Please enter a valid birth date", 
                            "Invalid Age", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    // Create member and add to list
                    HouseholdMember member = new HouseholdMember(
                        lastName, firstName, qualifier, age, birthday, 
                        civilStatus, sex, relationship
                    );
                    householdMembers.add(member);
                    memberTableModel.addRow(new Object[]{
                        lastName, firstName, qualifier, age, birthday, civilStatus, sex, relationship
                    });
                    memberDialog.dispose();
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(memberDialog, 
                        "Please enter a valid date in MM-DD-YYYY format!", 
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            StyledButton cancelButton = new StyledButton("Cancel", 
                BarangayColors.BUTTON_BLACK, Color.WHITE);
            cancelButton.setPreferredSize(new Dimension(100, 30));
            cancelButton.addActionListener(e -> memberDialog.dispose());
            
            buttonPanel.add(addButton);
            buttonPanel.add(cancelButton);
            
            gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
            panel.add(buttonPanel, gbc);
            
            // Age calculation on birthday field
            birthdayField.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    String bday = birthdayField.getText().trim();
                    if (!bday.isEmpty()) {
                        try {
                            LocalDate birthDate = DateUtils.parseDisplay(bday);
                            LocalDate currentDate = LocalDate.now();
                            int age = Period.between(birthDate, currentDate).getYears();
                            ageField.setText(String.valueOf(age));
                        } catch (DateTimeParseException ex) {
                            // Ignore
                        }
                    }
                }
            });
            
            memberDialog.add(panel);
            memberDialog.setVisible(true);
        }
        
        // Method to remove selected member
        private void removeSelectedMember() {
            int selectedRow = memberTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog, 
                    "Please select a household member to remove!", 
                    "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            householdMembers.remove(selectedRow);
            memberTableModel.removeRow(selectedRow);
        }
        
        // Method to show dialog and return whether saved
        public boolean showDialog() {
            dialog.setVisible(true);
            return saved;
        }
        
        // Getter for created/edited resident
        public Resident getResident() {
            return resident;
        }
        
        // Method to save resident
        private void saveResident() {
            try {
                // Validate required fields
                if (firstNameField.getText().trim().isEmpty() ||
                    lastNameField.getText().trim().isEmpty() ||
                    birthdayField.getText().trim().isEmpty() ||
                    addressField.getText().trim().isEmpty() ||
                    contactField.getText().trim().isEmpty() ||
                    positionField.getText().trim().isEmpty()) {
                    
                    JOptionPane.showMessageDialog(dialog, 
                        "Please fill in all required fields (marked with *)!", 
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                // Parse form data
                int id = Integer.parseInt(idField.getText().trim());
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String qualifier = qualifierField.getText().trim();
                String birthday = birthdayField.getText().trim();
                String sex = (String) sexComboBox.getSelectedItem();
                String address = addressField.getText().trim();
                String contact = contactField.getText().trim();
                String position = positionField.getText().trim();
                String maritalStatus = (String) civilStatusComboBox.getSelectedItem();
                
                // Validate phone number
                if (!isValidPhoneNumber(contact)) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Contact number must start with 09 or +63 and be 11-13 digits total!", 
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                // Validate employment
                String employment = (String) employmentComboBox.getSelectedItem();
                if (employment == null || employment.equals("Select employment status")) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Please select an employment status!", 
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                // Handle religion
                String religion = (String) religionComboBox.getSelectedItem();
                if ("Other".equals(religion)) {
                    religion = religionOtherField.getText().trim();
                    if (religion.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, 
                            "Please specify religion in the text field!", 
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                
                // Handle income bracket
                String incomeSelection = (String) incomeComboBox.getSelectedItem();
                int incomeBracket = 0;
                if (incomeSelection != null && !incomeSelection.equals("Select income level")) {
                    if (incomeSelection.equals("Less than ₱20,000")) incomeBracket = 15000;
                    else if (incomeSelection.equals("₱20,000 - ₱40,000")) incomeBracket = 30000;
                    else if (incomeSelection.equals("₱40,001 - ₱60,000")) incomeBracket = 50000;
                    else if (incomeSelection.equals("₱60,001 - ₱80,000")) incomeBracket = 70000;
                    else if (incomeSelection.equals("₱80,001 - ₱100,000")) incomeBracket = 90000;
                    else if (incomeSelection.equals("More than ₱100,000")) incomeBracket = 120000;
                }
                
                // Calculate age from birthday
                LocalDate birthDate = DateUtils.parseDisplay(birthday);
                LocalDate currentDate = LocalDate.now();
                int age = Period.between(birthDate, currentDate).getYears();
                
                if (age < 0 || age > 150) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Please enter a valid birth date", 
                        "Invalid Age", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                // Create or update resident
                if (resident == null) {
                    // Create new resident
                    resident = new Resident(
                        id, firstName, mInitialField.getText().trim(), lastName, qualifier,
                        age, birthday, sex, medicalConditionField.getText().trim(),
                        incomeBracket,
                        motherTongueField.getText().trim(),
                        religion,
                        employment,
                        maritalStatus,
                        address,
                        position,
                        contact,
                        occupationField.getText().trim()
                    );
                    
                    // Add household members
                    for (HouseholdMember member : householdMembers) {
                        resident.addHouseholdMember(member);
                    }
                    
                } else {
                    // Update existing resident
                    resident.setFirstName(firstName);
                    resident.setMInitial(mInitialField.getText().trim());
                    resident.setLastName(lastName);
                    resident.setQualifier(qualifier);
                    resident.setAge(age);
                    resident.setBirthday(birthday);
                    resident.setSex(sex);
                    resident.setMedicalCondition(medicalConditionField.getText().trim());
                    resident.setIncomeBracket(incomeBracket);
                    resident.setMotherTongue(motherTongueField.getText().trim());
                    resident.setReligion(religion);
                    resident.setEmployment(employment);
                    resident.setMaritalStatus(maritalStatus);
                    resident.setAddress(address);
                    resident.setPosition(position);
                    resident.setContactNumber(contact);
                    resident.setOccupation(occupationField.getText().trim());
                    resident.setHouseholdMembers(new ArrayList<>(householdMembers));
                }
                
                saved = true;
                dialog.dispose();
                
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(dialog, 
                    "Please enter a valid date in MM-DD-YYYY format!", 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(dialog, 
                    "Please enter valid numbers for numeric fields!", 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        // Helper method to validate phone number
        private boolean isValidPhoneNumber(String phone) {
            if (phone == null || phone.trim().isEmpty()) return false;
            phone = phone.trim().replaceAll("[\\s-]", "");
            if (phone.matches("^09\\d{9}$")) return true;
            if (phone.matches("^\\+63\\d{10}$")) return true;
            return false;
        }
    }