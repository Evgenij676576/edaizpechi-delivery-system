package com.edaizpechi.ui.components;

import com.edaizpechi.ui.AppIcon;
import javax.swing.*;
import java.awt.*;

/**
 * Приветственная панель с иконкой приложения
 */
public class WelcomePanel extends JPanel {
    
    public WelcomePanel() {
        setLayout(new GridBagLayout());
        setOpaque(false);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        
        // Большая иконка приложения с пульсацией
        JLabel iconLabel = new JLabel(AppIcon.createImageIcon(200)) {
            private float scale = 1.0f;
            private boolean growing = true;
            
            {
                Timer pulseTimer = new Timer(50, e -> {
                    if (growing) {
                        scale += 0.01f;
                        if (scale >= 1.05f) {
                            growing = false;
                        }
                    } else {
                        scale -= 0.01f;
                        if (scale <= 0.95f) {
                            growing = true;
                        }
                    }
                    repaint();
                });
                pulseTimer.start();
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int w = getIcon().getIconWidth();
                int h = getIcon().getIconHeight();
                int newW = (int) (w * scale);
                int newH = (int) (h * scale);
                int x = (getWidth() - newW) / 2;
                int y = (getHeight() - newH) / 2;
                
                g2d.drawImage(((ImageIcon) getIcon()).getImage(), x, y, newW, newH, this);
            }
        };
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Название
        JLabel titleLabel = new JLabel("ЕДА ИЗ ПЕЧИ");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 52));
        titleLabel.setForeground(new Color(41, 128, 185));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Подзаголовок
        JLabel subtitleLabel = new JLabel("Система управления доставкой готовой еды");
        subtitleLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 22));
        subtitleLabel.setForeground(new Color(127, 140, 141));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Инструкция
        JLabel instructionLabel = new JLabel("Выберите раздел в меню слева для начала работы");
        instructionLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 18));
        instructionLabel.setForeground(new Color(149, 165, 166));
        instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        contentPanel.add(iconLabel);
        contentPanel.add(Box.createVerticalStrut(30));
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(subtitleLabel);
        contentPanel.add(Box.createVerticalStrut(40));
        contentPanel.add(instructionLabel);
        
        add(contentPanel);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        // Анимированный градиентный фон
        int w = getWidth();
        int h = getHeight();
        
        // Многослойный градиент
        GradientPaint gp1 = new GradientPaint(0, 0, new Color(236, 240, 241), 0, h / 2, new Color(255, 255, 255));
        g2d.setPaint(gp1);
        g2d.fillRect(0, 0, w, h / 2);
        
        GradientPaint gp2 = new GradientPaint(0, h / 2, new Color(255, 255, 255), 0, h, new Color(245, 247, 250));
        g2d.setPaint(gp2);
        g2d.fillRect(0, h / 2, w, h / 2);
        
        // Декоративные круги
        g2d.setColor(new Color(52, 152, 219, 20));
        g2d.fillOval(w - 200, -100, 300, 300);
        g2d.setColor(new Color(46, 204, 113, 15));
        g2d.fillOval(-100, h - 200, 300, 300);
        g2d.setColor(new Color(155, 89, 182, 10));
        g2d.fillOval(w / 2 - 150, h / 2 - 150, 300, 300);
    }
}
