package ucomponents;

import java.awt.*;
import javax.swing.border.*;

import utils.*;

class RoundedBorder extends AbstractBorder {
    // Encapsulation: private fields with implicit getters/setters through constructor
    private int radius;        // Border radius size
    private Color borderColor; // Border color
    
    // Constructor with default border color - setter method
    public RoundedBorder(int radius) {
        this.radius = radius;
        this.borderColor = BarangayColors.BORDER_COLOR;
    }
    
    // Constructor with custom border color - setter method
    public RoundedBorder(int radius, Color borderColor) {
        this.radius = radius;
        this.borderColor = borderColor;
    }
    
    // Override paintBorder method - polymorphism (runtime polymorphism)
    // Draws rounded rectangle border
    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(borderColor);
        g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        g2.dispose();
    }
    
    // Override getBorderInsets method - polymorphism
    // Returns border insets based on radius
    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(radius/2, radius, radius/2, radius);
    }
}
