package com.edaizpechi.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Стилизованная кнопка с градиентом и эффектами наведения
 */
public class StyledButton extends JButton {
    private Color color1;
    private Color color2;
    private Color hoverColor1;
    private Color hoverColor2;
    private float hoverProgress = 0f;
    private Timer animationTimer;
    
    public StyledButton(String text, Color color) {
        super(text);
        this.color1 = color;
        this.color2 = color.darker();
        this.hoverColor1 = color.brighter();
        this.hoverColor2 = color;
        
        setForeground(Color.WHITE);
        setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                startAnimation(true);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                startAnimation(false);
            }
        });
    }
    
    private void startAnimation(boolean forward) {
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }
        
        animationTimer = new Timer(20, e -> {
            if (forward) {
                hoverProgress += 0.1f;
                if (hoverProgress >= 1f) {
                    hoverProgress = 1f;
                    ((Timer) e.getSource()).stop();
                }
            } else {
                hoverProgress -= 0.1f;
                if (hoverProgress <= 0f) {
                    hoverProgress = 0f;
                    ((Timer) e.getSource()).stop();
                }
            }
            repaint();
        });
        animationTimer.start();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Интерполяция цветов
        int r1 = (int) (color1.getRed() + (hoverColor1.getRed() - color1.getRed()) * hoverProgress);
        int g1 = (int) (color1.getGreen() + (hoverColor1.getGreen() - color1.getGreen()) * hoverProgress);
        int b1 = (int) (color1.getBlue() + (hoverColor1.getBlue() - color1.getBlue()) * hoverProgress);
        
        int r2 = (int) (color2.getRed() + (hoverColor2.getRed() - color2.getRed()) * hoverProgress);
        int g2 = (int) (color2.getGreen() + (hoverColor2.getGreen() - color2.getGreen()) * hoverProgress);
        int b2 = (int) (color2.getBlue() + (hoverColor2.getBlue() - color2.getBlue()) * hoverProgress);
        
        Color c1 = new Color(r1, g1, b1);
        Color c2 = new Color(r2, g2, b2);
        
        // Тень
        if (hoverProgress > 0) {
            g2d.setColor(new Color(0, 0, 0, (int) (40 * hoverProgress)));
            g2d.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 12, 12);
        }
        
        // Градиент
        GradientPaint gp = new GradientPaint(0, 0, c1, 0, getHeight(), c2);
        g2d.setPaint(gp);
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        
        // Блик сверху
        g2d.setColor(new Color(255, 255, 255, (int) (50 + 30 * hoverProgress)));
        g2d.fillRoundRect(0, 0, getWidth(), getHeight() / 3, 12, 12);
        
        super.paintComponent(g);
    }
    
    public static StyledButton createPrimaryButton(String text) {
        return new StyledButton(text, new Color(41, 128, 185));
    }
    
    public static StyledButton createSuccessButton(String text) {
        return new StyledButton(text, new Color(39, 174, 96));
    }
    
    public static StyledButton createDangerButton(String text) {
        return new StyledButton(text, new Color(192, 57, 43));
    }
    
    public static StyledButton createWarningButton(String text) {
        return new StyledButton(text, new Color(211, 84, 0));
    }
    
    public static StyledButton createInfoButton(String text) {
        return new StyledButton(text, new Color(142, 68, 173));
    }
}
