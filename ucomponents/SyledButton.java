package ucomponents;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import utils.*;

class StyledButton extends JButton {
    // Encapsulation: private fields for button states
    private Color normalColor;  // Normal state color
    private Color hoverColor;   // Hover state color
    private Color activeColor;  // Active/pressed state color
    private Color textColor;    // Text color
    
    // Constructor with default black styling - setter method
    public StyledButton(String text) {
        super(text);
        this.normalColor = BarangayColors.BUTTON_BLACK;
        this.hoverColor = BarangayColors.BUTTON_HOVER;
        this.activeColor = BarangayColors.BUTTON_ACTIVE;
        this.textColor = Color.WHITE;
        setupButton();
    }
    
    // Constructor with custom colors - setter method
    public StyledButton(String text, Color bgColor, Color fgColor) {
        super(text);
        this.normalColor = bgColor;
        this.hoverColor = bgColor.brighter();
        this.activeColor = bgColor.darker();
        this.textColor = fgColor;
        setupButton();
    }
    
    // Private setup method - encapsulates button configuration
    private void setupButton() {
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(new RoundedBorder(5));
        setContentAreaFilled(false);
        setOpaque(true);
        setBackground(normalColor);
        setForeground(textColor);
        
        // MouseListener for hover effects - event handling
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(hoverColor);
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(normalColor);
                }
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(activeColor);
                }
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(hoverColor);
                }
            }
        });
    }
    
    // Override paintComponent for custom rendering - polymorphism
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Set color based on button state
        if (getModel().isPressed()) {
            g2.setColor(activeColor);
        } else if (getModel().isRollover()) {
            g2.setColor(hoverColor);
        } else {
            g2.setColor(getBackground());
        }
        
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
        g2.dispose();
        super.paintComponent(g);
    }
}