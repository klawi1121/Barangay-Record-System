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

public class ResidentDetailsDialog extends JDialog {
        private Resident resident;
        
        // Constructor
        public ResidentDetailsDialog(JFrame parent, Resident resident) {
            super(parent, "Resident Details", true);
            this.resident = resident;
            
            setSize(500, 650);
            setLocationRelativeTo(parent);
            setResizable(false);
            
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(Color.WHITE);
            mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            // Header
            JLabel titleLabel = new JLabel("Resident Information");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
            
            JLabel nameLabel = new JLabel(resident.getFullName());
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            nameLabel.setForeground(BarangayColors.TEXT_COLOR);
            nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
            
            JLabel idLabel = new JLabel("ID: " + String.format("%06d", resident.getResidentID()));
            idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            idLabel.setForeground(Color.GRAY);
            idLabel.setHorizontalAlignment(SwingConstants.CENTER);
            
            JPanel headerPanel = new JPanel(new GridLayout(3, 1, 0, 2));
            headerPanel.setBackground(Color.WHITE);
            headerPanel.add(titleLabel);
            headerPanel.add(nameLabel);
            headerPanel.add(idLabel);
            
            // Details panel
            JPanel detailsPanel = new JPanel(new GridBagLayout());
            detailsPanel.setBackground(Color.WHITE);
            detailsPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(2, 5, 2, 5);
            
            int row = 0;
            
            // Personal details
            addDetailRow(detailsPanel, gbc, row++, "First Name:", resident.getFirstName());
            addDetailRow(detailsPanel, gbc, row++, "Middle Initial:", resident.getMInitial());
            addDetailRow(detailsPanel, gbc, row++, "Last Name:", resident.getLastName());
            addDetailRow(detailsPanel, gbc, row++, "Qualifier:", resident.getQualifier());
            addDetailRow(detailsPanel, gbc, row++, "Age:", String.valueOf(resident.getAge()));
            addDetailRow(detailsPanel, gbc, row++, "Birthday:", resident.getBirthday());
            addDetailRow(detailsPanel, gbc, row++, "Sex:", resident.getSex());
            addDetailRow(detailsPanel, gbc, row++, "Civil Status:", resident.getMaritalStatus());
            addDetailRow(detailsPanel, gbc, row++, "Religion:", resident.getReligion());
            addDetailRow(detailsPanel, gbc, row++, "Address:", resident.getAddress());
            addDetailRow(detailsPanel, gbc, row++, "Contact:", resident.getContactNumber());
            addDetailRow(detailsPanel, gbc, row++, "Occupation:", resident.getOccupation());
            addDetailRow(detailsPanel, gbc, row++, "Position:", resident.getPosition());
            addDetailRow(detailsPanel, gbc, row++, "Household Head:", 
                resident.isHouseholdHead() ? "Yes" : "ID: " + String.format("%06d", resident.getHouseholdHeadID()));
            
            // Household members
            if (!resident.getHouseholdMembers().isEmpty()) {
                addDetailRow(detailsPanel, gbc, row++, "Other Occupants:", "");
                for (int i = 0; i < resident.getHouseholdMembers().size(); i++) {
                    HouseholdMember member = resident.getHouseholdMembers().get(i);
                    addDetailRow(detailsPanel, gbc, row++, "  " + (i + 1) + ".", 
                        member.getFullName() + " (Age: " + member.getAge() + ", " + 
                        member.getSex() + ", " + member.getRelationship() + ")");
                }
            }
            
            // System information
            addDetailRow(detailsPanel, gbc, row++, "Status:", resident.getStatus().toString());
            addDetailRow(detailsPanel, gbc, row++, "Registered:", 
                DateUtils.formatDisplay(resident.getCreatedAt()));
            
            JScrollPane scrollPane = new JScrollPane(detailsPanel);
            scrollPane.setBorder(null);
            
            // Close button
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonPanel.setBackground(Color.WHITE);
            
            StyledButton closeButton = new StyledButton("Close", 
                BarangayColors.PRIMARY_BLUE, Color.WHITE);
            closeButton.setPreferredSize(new Dimension(100, 32));
            closeButton.addActionListener(e -> dispose());
            
            buttonPanel.add(closeButton);
            
            mainPanel.add(headerPanel, BorderLayout.NORTH);
            mainPanel.add(scrollPane, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);
            
            add(mainPanel);
        }
        
        // Helper method to add detail row
        private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 1;
            gbc.anchor = GridBagConstraints.EAST;
            
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(BarangayColors.TEXT_COLOR);
            panel.add(lbl, gbc);
            
            gbc.gridx = 1;
            gbc.anchor = GridBagConstraints.WEST;
            
            JTextField field = new JTextField(value != null ? value : "");
            field.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            field.setEditable(false);
            field.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));
            field.setBackground(BarangayColors.LIGHT_BACKGROUND);
            field.setPreferredSize(new Dimension(250, 22));
            panel.add(field, gbc);
        }
    }
