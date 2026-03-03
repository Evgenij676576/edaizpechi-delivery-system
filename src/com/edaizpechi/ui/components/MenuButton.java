package com.edaizpechi.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Кнопка бокового меню с анимацией
 */
public class MenuButton extends JButton {
    private boolean isSelected = false;
    private Color normalColor = new Color(52, 73, 94);
    private Color hoverColor = new Color(41, 128, 185);
    private Color selectedColor = new Color(52, 152, 219);
    private boolean isHovered = false;
    private float animationProgress = 0f;
    private Timer animationTimer;
    
    public MenuButton(String icon, String text) {
        super("<html><div style='text-align: left; padding: 1px;'>" +
              "<span style='font-size: 18px;'>" + icon + "</span> " +
              "<span style='font-size: 16px; font-weight: bold;'>" + text + "</span>" +
              "</div></html>");
        
        setHorizontalAlignment(SwingConstants.LEFT);
        setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(260, 52));
        setMaximumSize(new Dimension(260, 52));
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!isSelected) {
                    isHovered = true;
                    startAnimation(true);
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                if (!isSelected) {
                    startAnimation(false);
                }
            }
        });
    }
    
    private void startAnimation(boolean forward) {
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }
        
        animationTimer = new Timer(20, e -> {
            if (forward) {
                animationProgress += 0.1f;
                if (animationProgress >= 1f) {
                    animationProgress = 1f;
                    ((Timer) e.getSource()).stop();
                }
            } else {
                animationProgress -= 0.1f;
                if (animationProgress <= 0f) {
                    animationProgress = 0f;
                    ((Timer) e.getSource()).stop();
                }
            }
            repaint();
        });
        animationTimer.start();
    }
    
    public void setSelected(boolean selected) {
        this.isSelected = selected;
        if (selected) {
            animationProgress = 1f;
        }
        repaint();
    }
    
    public boolean isSelected() {
        return isSelected;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        Color bgColor;
        if (isSelected) {
            bgColor = selectedColor;
        } else {
            // Плавный переход цвета
            int r = (int) (normalColor.getRed() + (hoverColor.getRed() - normalColor.getRed()) * animationProgress);
            int g_val = (int) (normalColor.getGreen() + (hoverColor.getGreen() - normalColor.getGreen()) * animationProgress);
            int b = (int) (normalColor.getBlue() + (hoverColor.getBlue() - normalColor.getBlue()) * animationProgress);
            bgColor = new Color(r, g_val, b);
        }
        
        g2d.setColor(bgColor);
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        
        // Левая полоска для выбранной кнопки с анимацией
        if (isSelected || animationProgress > 0) {
            int barWidth = (int) (6 * (isSelected ? 1f : animationProgress));
            g2d.setColor(new Color(46, 204, 113));
            g2d.fillRoundRect(0, 0, barWidth, getHeight(), 6, 6);
        }
        
        // Тень при наведении
        if (isHovered || isSelected) {
            g2d.setColor(new Color(0, 0, 0, (int) (30 * animationProgress)));
            g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 12, 12);
        }
        
        super.paintComponent(g);
    }
}
