package com.edaizpechi.ui.components;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Стилизованная панель с тенью и скругленными углами
 */
public class StyledPanel extends JPanel {
    private Color shadowColor = new Color(0, 0, 0, 30);
    private int shadowSize = 5;
    private int cornerRadius = 15;
    
    public StyledPanel() {
        super();
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(shadowSize, shadowSize, shadowSize, shadowSize));
    }
    
    public StyledPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(shadowSize, shadowSize, shadowSize, shadowSize));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Рисуем тень
        g2d.setColor(shadowColor);
        for (int i = 0; i < shadowSize; i++) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
            g2d.fillRoundRect(
                shadowSize - i, 
                shadowSize - i, 
                getWidth() - shadowSize * 2 + i * 2, 
                getHeight() - shadowSize * 2 + i * 2, 
                cornerRadius, 
                cornerRadius
            );
        }
        
        // Рисуем основной фон
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        g2d.setColor(getBackground());
        g2d.fillRoundRect(
            shadowSize, 
            shadowSize, 
            getWidth() - shadowSize * 2, 
            getHeight() - shadowSize * 2, 
            cornerRadius, 
            cornerRadius
        );
        
        super.paintComponent(g);
    }
    
    public void setShadowSize(int size) {
        this.shadowSize = size;
        setBorder(BorderFactory.createEmptyBorder(shadowSize, shadowSize, shadowSize, shadowSize));
        repaint();
    }
    
    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }
    
    public static StyledPanel createCard() {
        StyledPanel panel = new StyledPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(5, 5, 5, 5),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        return panel;
    }
}
