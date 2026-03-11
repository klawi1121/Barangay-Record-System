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

class ReportsPanel extends JPanel {
        private User reportUser;                     // Current user
        private List<Resident> reportResidents;      // Residents list (from master file)
        
        // Constructor
        public ReportsPanel(User user, List<Resident> residents, List<ArchiveRecord> archive) {
            this.reportUser = user;
            this.reportResidents = residents;
            
            setLayout(new BorderLayout());
            setBackground(BarangayColors.LIGHT_BACKGROUND);
            
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(Color.WHITE);
            mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            JLabel titleLabel = new JLabel("Barangay Reports & Analytics");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            titleLabel.setForeground(BarangayColors.PRIMARY_BLUE);
            
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(Color.WHITE);
            headerPanel.add(titleLabel, BorderLayout.WEST);
            
            JLabel dateLabel = new JLabel("As of: " + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
            dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            dateLabel.setForeground(Color.GRAY);
            headerPanel.add(dateLabel, BorderLayout.EAST);
            
            // Report cards grid
            JPanel reportsGrid = new JPanel(new GridLayout(2, 2, 20, 20));
            reportsGrid.setBackground(Color.WHITE);
            reportsGrid.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
            
            reportsGrid.add(createReportCard("Demographic Summary", 
                "Overview of barangay population statistics including average age and sex percentages", new Color(76, 175, 80), 
                e -> showDemographicSummary()));
            reportsGrid.add(createReportCard("Sex Distribution", 
                "Breakdown by male and female (including all household members)", new Color(33, 150, 243),
                e -> showSexSummary()));
            reportsGrid.add(createReportCard("Age Group Analysis", 
                "Distribution across age categories (including all household members)", new Color(255, 152, 0),
                e -> showAgeGroupSummary()));
            reportsGrid.add(createReportCard("Household Summary", 
                "Number of households and population", new Color(156, 39, 176),
                e -> showHouseholdSummary()));
            
            mainPanel.add(headerPanel, BorderLayout.NORTH);
            mainPanel.add(reportsGrid, BorderLayout.CENTER);
            
            add(mainPanel, BorderLayout.CENTER);
        }
        
        // Method to create report card with hover effect
        private JPanel createReportCard(String title, String description, Color accentColor, ActionListener listener) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BarangayColors.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            ));
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            // Mouse hover effects
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    card.setBackground(BarangayColors.LIGHT_BACKGROUND);
                    card.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(accentColor, 2),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                    ));
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    card.setBackground(Color.WHITE);
                    card.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(BarangayColors.BORDER_COLOR, 1),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                    ));
                }
                
                @Override
                public void mouseClicked(MouseEvent e) {
                    listener.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, null));
                }
            });
            
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            titleLabel.setForeground(BarangayColors.TEXT_COLOR);
            
            JLabel descLabel = new JLabel(description);
            descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            descLabel.setForeground(Color.GRAY);
            
            JPanel textPanel = new JPanel(new GridLayout(2, 1));
            textPanel.setBackground(card.getBackground());
            textPanel.add(titleLabel);
            textPanel.add(descLabel);
            
            JLabel iconLabel = new JLabel(">");
            iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            iconLabel.setForeground(accentColor);
            
            card.add(textPanel, BorderLayout.CENTER);
            card.add(iconLabel, BorderLayout.EAST);
            
            return card;
        }
        
        // Method to show demographic summary
        private void showDemographicSummary() {
            int totalResidents = 0;
            int totalPopulation = 0;
            int households = 0;
            int totalAgeSum = 0;
            int maleCount = 0;
            int femaleCount = 0;
            
            // Calculate from residents_secure.dat data
            for (Resident r : reportResidents) {
                if (r.getStatus() == Resident.ResidentStatus.ACTIVE) {
                    totalResidents++;
                    totalPopulation += r.getTotalPopulation();
                    if (r.isHouseholdHead()) households++;
                    
                    // For average age calculation
                    totalAgeSum += r.getAge();
                    
                    // For sex percentage
                    if (r.getSex() != null) {
                        if (r.getSex().equalsIgnoreCase("male")) maleCount++;
                        else if (r.getSex().equalsIgnoreCase("female")) femaleCount++;
                    }
                    
                    // Add household members to counts
                    for (HouseholdMember member : r.getHouseholdMembers()) {
                        totalAgeSum += member.getAge();
                        if (member.getSex() != null) {
                            if (member.getSex().equalsIgnoreCase("male")) maleCount++;
                            else if (member.getSex().equalsIgnoreCase("female")) femaleCount++;
                        }
                    }
                }
            }
            
            double avgAge = totalPopulation > 0 ? (double) totalAgeSum / totalPopulation : 0;
            double malePct = totalPopulation > 0 ? (maleCount * 100.0 / totalPopulation) : 0;
            double femalePct = totalPopulation > 0 ? (femaleCount * 100.0 / totalPopulation) : 0;
            
            String message = String.format(
                "<html><div style='width: 450px;'>" +
                "<h2 style='color: #2F5D8A;'>Barangay Demographic Summary</h2>" +
                "<hr>" +
                "<table style='width: 100%%; border-collapse: collapse;'>" +
                "<tr><td style='padding: 8px;'><b>Total Registered Residents (Heads):</b></td><td style='padding: 8px;'>%d</td></tr>" +
                "<tr style='background-color: #f5f5f5;'><td style='padding: 8px;'><b>Total Population (including household members):</b></td><td style='padding: 8px;'>%d</td></tr>" +
                "<tr><td style='padding: 8px;'><b>Total Households:</b></td><td style='padding: 8px;'>%d</td></tr>" +
                "<tr style='background-color: #f5f5f5;'><td style='padding: 8px;'><b>Average Age:</b></td><td style='padding: 8px;'>%.1f years</td></tr>" +
                "<tr><td style='padding: 8px;'><b>Male Percentage:</b></td><td style='padding: 8px;'>%.1f%% (%d individuals)</td></tr>" +
                "<tr style='background-color: #f5f5f5;'><td style='padding: 8px;'><b>Female Percentage:</b></td><td style='padding: 8px;'>%.1f%% (%d individuals)</td></tr>" +
                "<tr><td style='padding: 8px;'><b>Report Date:</b></td><td style='padding: 8px;'>%s</td></tr>" +
                "</table>" +
                "</div></html>",
                totalResidents, totalPopulation, households, avgAge, malePct, maleCount, femalePct, femaleCount,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            );
            
            JOptionPane.showMessageDialog(this, message, 
                "Demographic Summary", JOptionPane.INFORMATION_MESSAGE);
        }
        
        // Method to show sex distribution
        private void showSexSummary() {
            int male = 0, female = 0;
            
            // Count including household members
            for (Resident r : reportResidents) {
                if (r.getStatus() == Resident.ResidentStatus.ACTIVE) {
                    if (r.getSex() != null) {
                        if (r.getSex().equalsIgnoreCase("male")) male++;
                        else if (r.getSex().equalsIgnoreCase("female")) female++;
                    }
                    
                    for (HouseholdMember member : r.getHouseholdMembers()) {
                        if (member.getSex() != null) {
                            if (member.getSex().equalsIgnoreCase("male")) male++;
                            else if (member.getSex().equalsIgnoreCase("female")) female++;
                        }
                    }
                }
            }
            
            int total = male + female;
            double malePct = total > 0 ? (male * 100.0 / total) : 0;
            double femalePct = total > 0 ? (female * 100.0 / total) : 0;
            
            String message = String.format(
                "<html><div style='width: 450px;'>" +
                "<h2 style='color: #2F5D8A;'>Barangay Sex Distribution</h2>" +
                "<p><i>Note: Includes all household members with sex data.</i></p>" +
                "<hr>" +
                "<table style='width: 100%%; border-collapse: collapse;'>" +
                "<tr style='background-color: #e3f2fd;'><td style='padding: 10px;'><b>Male:</b></td>" +
                "<td style='padding: 10px;'>%d individuals</td>" +
                "<td style='padding: 10px;'><b>%.1f%%</b></td></tr>" +
                "<tr style='background-color: #fce4ec;'><td style='padding: 10px;'><b>Female:</b></td>" +
                "<td style='padding: 10px;'>%d individuals</td>" +
                "<td style='padding: 10px;'><b>%.1f%%</b></td></tr>" +
                "<tr style='background-color: #f5f5f5;'><td style='padding: 10px;'><b>Total Population:</b></td>" +
                "<td style='padding: 10px;' colspan='2'><b>%d individuals</b></td></tr>" +
                "</table>" +
                "</div></html>",
                male, malePct, female, femalePct, total
            );
            
            JOptionPane.showMessageDialog(this, message, 
                "Sex Distribution Report", JOptionPane.INFORMATION_MESSAGE);
        }
        
        // Method to show age group analysis
        private void showAgeGroupSummary() {
            Map<String, Integer> ageGroups = new LinkedHashMap<>();
            ageGroups.put("Children (0-12)", 0);
            ageGroups.put("Teens (13-19)", 0);
            ageGroups.put("Young Adults (20-35)", 0);
            ageGroups.put("Adults (36-59)", 0);
            ageGroups.put("Seniors (60+)", 0);
            
            // Count including household members
            for (Resident r : reportResidents) {
                if (r.getStatus() == Resident.ResidentStatus.ACTIVE) {
                    int age = r.getAge();
                    categorizeAge(ageGroups, age);
                    
                    for (HouseholdMember member : r.getHouseholdMembers()) {
                        categorizeAge(ageGroups, member.getAge());
                    }
                }
            }
            
            int total = 0;
            for (int count : ageGroups.values()) {
                total += count;
            }
            
            StringBuilder rows = new StringBuilder();
            String[] colors = {"#e8f5e9", "#f1f8e9", "#fff3e0", "#ffecb3", "#ffccbc"};
            int i = 0;
            
            for (Map.Entry<String, Integer> entry : ageGroups.entrySet()) {
                double percentage = total > 0 ? (entry.getValue() * 100.0 / total) : 0;
                rows.append(String.format(
                    "<tr style='background-color: %s;'><td style='padding: 10px;'><b>%s</b></td>" +
                    "<td style='padding: 10px;'>%d individuals</td>" +
                    "<td style='padding: 10px;'><b>%.1f%%</b></td></tr>",
                    colors[i % colors.length], entry.getKey(), entry.getValue(), percentage
                ));
                i++;
            }
            
            String message = String.format(
                "<html><div style='width: 500px;'>" +
                "<h2 style='color: #2F5D8A;'>Barangay Age Group Distribution</h2>" +
                "<p><i>Note: Includes all household members.</i></p>" +
                "<hr>" +
                "<table style='width: 100%%; border-collapse: collapse;'>%s" +
                "<tr style='background-color: #f5f5f5;'><td style='padding: 10px;'><b>Total Population:</b></td>" +
                "<td style='padding: 10px;' colspan='2'><b>%d individuals</b></td></tr>" +
                "</table>" +
                "</div></html>",
                rows.toString(), total
            );
            
            JOptionPane.showMessageDialog(this, message, 
                "Age Group Analysis", JOptionPane.INFORMATION_MESSAGE);
        }
        
        // Helper method to categorize age
        private void categorizeAge(Map<String, Integer> ageGroups, int age) {
            if (age <= 12) ageGroups.put("Children (0-12)", ageGroups.get("Children (0-12)") + 1);
            else if (age <= 19) ageGroups.put("Teens (13-19)", ageGroups.get("Teens (13-19)") + 1);
            else if (age <= 35) ageGroups.put("Young Adults (20-35)", ageGroups.get("Young Adults (20-35)") + 1);
            else if (age <= 59) ageGroups.put("Adults (36-59)", ageGroups.get("Adults (36-59)") + 1);
            else ageGroups.put("Seniors (60+)", ageGroups.get("Seniors (60+)") + 1);
        }
        
        // Method to show household summary
        private void showHouseholdSummary() {
            int households = 0;
            int totalPopulation = 0;
            
            for (Resident r : reportResidents) {
                if (r.isHouseholdHead() && r.getStatus() == Resident.ResidentStatus.ACTIVE) {
                    households++;
                    totalPopulation += r.getHouseholdSize();
                }
            }
            
            String message = String.format(
                "<html><div style='width: 450px;'>" +
                "<h2 style='color: #2F5D8A;'>Barangay Household Summary</h2>" +
                "<hr>" +
                "<table style='width: 100%%; border-collapse: collapse;'>" +
                "<tr><td style='padding: 8px;'><b>Total Households:</b></td><td style='padding: 8px;'>%d</td></tr>" +
                "<tr style='background-color: #f5f5f5;'><td style='padding: 8px;'><b>Total Population (including household members):</b></td><td style='padding: 8px;'>%d</td></tr>" +
                "<tr><td style='padding: 8px;'><b>Report Date:</b></td><td style='padding: 8px;'>%s</td></tr>" +
                "</table>" +
                "</div></html>",
                households, totalPopulation,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            );
            
            JOptionPane.showMessageDialog(this, message, 
                "Household Summary Report", JOptionPane.INFORMATION_MESSAGE);
        }
    }
