package com.edaizpechi.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Генератор иконки приложения
 */
public class AppIcon {
    
    public static Image createIcon(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        
        // Включаем сглаживание
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        // Рисуем круглый фон с градиентом
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(230, 126, 34),
            size, size, new Color(231, 76, 60)
        );
        g2d.setPaint(gradient);
        g2d.fillOval(2, 2, size - 4, size - 4);
        
        // Рисуем тень
        g2d.setColor(new Color(0, 0, 0, 50));
        g2d.fillOval(4, 4, size - 8, size - 8);
        
        // Рисуем внутренний круг (тарелка)
        g2d.setColor(new Color(255, 220, 180));
        g2d.fillOval(size / 6, size / 6, size * 2 / 3, size * 2 / 3);
        
        // Рисуем пиццу
        int centerX = size / 2;
        int centerY = size / 2;
        int pizzaSize = size / 2;
        
        // Основа пиццы
        g2d.setColor(new Color(255, 200, 100));
        g2d.fillOval(centerX - pizzaSize / 2, centerY - pizzaSize / 2, pizzaSize, pizzaSize);
        
        // Кусочки (треугольники)
        g2d.setColor(new Color(230, 126, 34));
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);
            int x1 = centerX;
            int y1 = centerY;
            int x2 = centerX + (int)(Math.cos(angle) * pizzaSize / 2);
            int y2 = centerY + (int)(Math.sin(angle) * pizzaSize / 2);
            int x3 = centerX + (int)(Math.cos(angle + Math.toRadians(45)) * pizzaSize / 2);
            int y3 = centerY + (int)(Math.sin(angle + Math.toRadians(45)) * pizzaSize / 2);
            
            if (i % 2 == 0) {
                g2d.drawLine(x1, y1, x2, y2);
            }
        }
        
        // Добавляем "начинку" (точки)
        g2d.setColor(new Color(231, 76, 60));
        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(i * 30 + 15);
            int radius = pizzaSize / 4 + (i % 2) * pizzaSize / 8;
            int x = centerX + (int)(Math.cos(angle) * radius);
            int y = centerY + (int)(Math.sin(angle) * radius);
            g2d.fillOval(x - 2, y - 2, 4, 4);
        }
        
        // Добавляем зеленые точки (базилик)
        g2d.setColor(new Color(46, 204, 113));
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45 + 22);
            int radius = pizzaSize / 3;
            int x = centerX + (int)(Math.cos(angle) * radius);
            int y = centerY + (int)(Math.sin(angle) * radius);
            g2d.fillOval(x - 2, y - 2, 4, 4);
        }
        
        // Обводка
        g2d.setColor(new Color(200, 100, 50));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(2, 2, size - 4, size - 4);
        
        g2d.dispose();
        return image;
    }
    
    public static ImageIcon createImageIcon(int size) {
        return new ImageIcon(createIcon(size));
    }
}
