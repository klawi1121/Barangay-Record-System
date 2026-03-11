package ucomponents;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

import utils.*;

class StyledTable extends JTable {
    // Constructor - sets up table styling and custom cell renderer
    public StyledTable(DefaultTableModel model) {
        super(model);
        setFont(new Font("Segoe UI", Font.PLAIN, 12));
        setRowHeight(28);
        setShowGrid(true);
        setGridColor(new Color(230, 230, 230));
        setSelectionBackground(new Color(47, 93, 138, 50));
        setSelectionForeground(BarangayColors.TEXT_COLOR);
        
        // Style table header
        getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        getTableHeader().setBackground(BarangayColors.TABLE_HEADER);
        getTableHeader().setForeground(BarangayColors.TEXT_COLOR);
        getTableHeader().setBorder(new LineBorder(BarangayColors.BORDER_COLOR, 1));
        getTableHeader().setReorderingAllowed(false);
        
        // Custom cell renderer for row coloring based on status
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Center align ID and age columns
                if (column == 0 || column == 2) {
                    setHorizontalAlignment(JLabel.CENTER);
                } else {
                    setHorizontalAlignment(JLabel.LEFT);
                }
                
                // Apply status-based background color if not selected
                if (!isSelected) {
                    int modelRow = convertRowIndexToModel(row);
                    DefaultTableModel model = (DefaultTableModel) table.getModel();
                    if (modelRow >= 0 && modelRow < model.getRowCount()) {
                        // Find status column index
                        int statusColumn = -1;
                        for (int i = 0; i < model.getColumnCount(); i++) {
                            if (model.getColumnName(i).equals("Status")) {
                                statusColumn = i;
                                break;
                            }
                        }
                        // Apply deceased color for DECEASED status
                        if (statusColumn >= 0) {
                            Object statusObj = model.getValueAt(modelRow, statusColumn);
                            if (statusObj != null && statusObj.toString().equals("DECEASED")) {
                                c.setBackground(BarangayColors.ARCHIVE_COLOR);
                            } else if (row % 2 == 0) {
                                c.setBackground(Color.WHITE);
                            } else {
                                c.setBackground(new Color(250, 250, 250));
                            }
                        }
                    } else if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(250, 250, 250));
                    }
                }
                
                ((JComponent)c).setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return c;
            }
        });
    }
}
