package com.edaizpechi.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Всплывающее уведомление
 */
public class NotificationPanel extends JPanel {
    private static final int NOTIFICATION_WIDTH = 350;
    private static final int NOTIFICATION_HEIGHT = 80;
    private static final int ANIMATION_DURATION = 300;
    
    public enum NotificationType {
        SUCCESS(new Color(46, 204, 113), "✓"),
        ERROR(new Color(231, 76, 60), "✗"),
        WARNING(new Color(230, 126, 34), "⚠"),
        INFO(new Color(52, 152, 219), "ℹ");
        
        final Color color;
        final String icon;
        
        NotificationType(Color color, String icon) {
            this.color = color;
            this.icon = icon;
        }
    }
    
    private NotificationType type;
    private String message;
    private float opacity = 0f;
    private Timer fadeTimer;
    
    public NotificationPanel(String message, NotificationType type) {
        this.message = message;
        this.type = type;
        
        setPreferredSize(new Dimension(NOTIFICATION_WIDTH, NOTIFICATION_HEIGHT));
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Закрытие по клику
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                closeNotification();
            }
        });
    }
    
    public void show(JFrame parent) {
        JWindow window = new JWindow(parent);
        window.setAlwaysOnTop(true);
        window.add(this);
        window.pack();
        
        // Позиция в правом верхнем углу
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Rectangle bounds = ge.getMaximumWindowBounds();
        int x = bounds.x + bounds.width - NOTIFICATION_WIDTH - 20;
        int y = bounds.y + 20;
        window.setLocation(x, y);
        
        window.setVisible(true);
        
        // Анимация появления
        Timer showTimer = new Timer(10, e -> {
            opacity += 0.05f;
            if (opacity >= 1f) {
                opacity = 1f;
                ((Timer) e.getSource()).stop();
                
                // Автоматическое скрытие через 3 секунды
                Timer hideTimer = new Timer(3000, evt -> {
                    fadeOut(window);
                });
                hideTimer.setRepeats(false);
                hideTimer.start();
            }
            repaint();
        });
        showTimer.start();
    }
    
    private void fadeOut(JWindow window) {
        Timer hideTimer = new Timer(10, e -> {
            opacity -= 0.05f;
            if (opacity <= 0f) {
                opacity = 0f;
                ((Timer) e.getSource()).stop();
                window.dispose();
            }
            repaint();
        });
        hideTimer.start();
    }
    
    private void closeNotification() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            fadeOut((JWindow) window);
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Прозрачность
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
        
        // Тень
        g2d.setColor(new Color(0, 0, 0, 50));
        g2d.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, 15, 15);
        
        // Фон
        g2d.setColor(Color.WHITE);
        g2d.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 15, 15);
        
        // Цветная полоска слева
        g2d.setColor(type.color);
        g2d.fillRoundRect(0, 0, 6, getHeight() - 4, 15, 15);
        
        // Иконка
        g2d.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 32));
        g2d.setColor(type.color);
        g2d.drawString(type.icon, 20, 50);
        
        // Текст
        g2d.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        g2d.setColor(new Color(52, 73, 94));
        
        // Разбиваем текст на строки
        FontMetrics fm = g2d.getFontMetrics();
        String[] words = message.split(" ");
        StringBuilder line = new StringBuilder();
        int y = 30;
        int maxWidth = getWidth() - 80;
        
        for (String word : words) {
            String testLine = line + (line.length() > 0 ? " " : "") + word;
            if (fm.stringWidth(testLine) > maxWidth) {
                g2d.drawString(line.toString(), 65, y);
                line = new StringBuilder(word);
                y += 20;
            } else {
                line.append((line.length() > 0 ? " " : "")).append(word);
            }
        }
        g2d.drawString(line.toString(), 65, y);
    }
    
    // Статические методы для быстрого показа
    public static void showSuccess(JFrame parent, String message) {
        new NotificationPanel(message, NotificationType.SUCCESS).show(parent);
    }
    
    public static void showError(JFrame parent, String message) {
        new NotificationPanel(message, NotificationType.ERROR).show(parent);
    }
    
    public static void showWarning(JFrame parent, String message) {
        new NotificationPanel(message, NotificationType.WARNING).show(parent);
    }
    
    public static void showInfo(JFrame parent, String message) {
        new NotificationPanel(message, NotificationType.INFO).show(parent);
    }
}
