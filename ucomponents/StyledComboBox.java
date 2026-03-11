package ucomponents;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

import utils.*;

class StyledComboBox<T> extends JComboBox<T> {
    // Constructor
    public StyledComboBox(T[] items) {
        super(items);
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setBackground(Color.WHITE);
        setBorder(new LineBorder(BarangayColors.BORDER_COLOR, 1));
        // Custom renderer for list items
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBorder(BorderFactory.createEmptyBorder(4, 5, 4, 5));
                return c;
            }
        });
    }
}