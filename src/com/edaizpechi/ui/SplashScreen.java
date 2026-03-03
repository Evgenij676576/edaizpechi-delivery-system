package com.edaizpechi.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Окно загрузки приложения
 */
public class SplashScreen extends JWindow {
    private JProgressBar progressBar;
    private JLabel statusLabel;
    
    public SplashScreen() {
        createSplashScreen();
    }
    
    private void createSplashScreen() {
        // Устанавливаем иконку
        setIconImage(AppIcon.createIcon(64));
        
        JPanel content = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                
                // Градиентный фон
                GradientPaint gp = new GradientPaint(0, 0, new Color(240, 242, 245), 0, h, new Color(255, 255, 255));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        content.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(41, 128, 185), 4, true),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        
        // Верхняя панель с логотипом и названием
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, new Color(41, 128, 185), w, 0, new Color(52, 152, 219));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        headerPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20));
        
        // Иконка приложения с анимацией
        JLabel iconLabel = new JLabel(AppIcon.createImageIcon(120), SwingConstants.CENTER) {
            private float alpha = 0.0f;
            
            {
                Timer fadeIn = new Timer(30, e -> {
                    alpha += 0.05f;
                    if (alpha >= 1.0f) {
                        alpha = 1.0f;
                        ((Timer) e.getSource()).stop();
                    }
                    repaint();
                });
                fadeIn.start();
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                super.paintComponent(g);
            }
        };
        iconLabel.setForeground(Color.WHITE);
        
        // Название
        JLabel titleLabel = new JLabel("ЕДА ИЗ ПЕЧИ", SwingConstants.CENTER);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Система управления доставкой", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(236, 240, 241));
        
        JPanel titlePanel = new JPanel(new GridLayout(3, 1, 0, 10));
        titlePanel.setOpaque(false);
        titlePanel.add(iconLabel);
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);
        
        headerPanel.add(titlePanel, BorderLayout.CENTER);
        
        // Центральная панель с прогресс-баром
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        
        progressBar = new JProgressBar(0, 100) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Фон прогресс-бара
                g2d.setColor(new Color(236, 240, 241));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Заполненная часть с градиентом
                int width = (int) ((getWidth() - 4) * (getValue() / 100.0));
                if (width > 0) {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(46, 204, 113), width, 0, new Color(39, 174, 96));
                    g2d.setPaint(gp);
                    g2d.fillRoundRect(2, 2, width, getHeight() - 4, 12, 12);
                }
                
                // Текст
                g2d.setColor(new Color(52, 73, 94));
                g2d.setFont(getFont());
                String text = getString();
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 2;
                g2d.drawString(text, x, y);
            }
        };
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(450, 35));
        progressBar.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        progressBar.setBorderPainted(false);
        progressBar.setOpaque(false);
        
        statusLabel = new JLabel("Инициализация...", SwingConstants.CENTER);
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        statusLabel.setForeground(new Color(52, 73, 94));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        centerPanel.add(progressBar, BorderLayout.CENTER);
        centerPanel.add(statusLabel, BorderLayout.SOUTH);
        
        // Нижняя панель с информацией
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 25, 20));
        
        JLabel versionLabel = new JLabel("Версия 1.0", SwingConstants.CENTER);
        versionLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
        versionLabel.setForeground(new Color(149, 165, 166));
        
        JLabel authorLabel = new JLabel("© 2026 Кафизов Евгений Александрович", SwingConstants.CENTER);
        authorLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        authorLabel.setForeground(new Color(149, 165, 166));
        
        footerPanel.add(versionLabel, BorderLayout.NORTH);
        footerPanel.add(authorLabel, BorderLayout.SOUTH);
        
        // Сборка
        content.add(headerPanel, BorderLayout.NORTH);
        content.add(centerPanel, BorderLayout.CENTER);
        content.add(footerPanel, BorderLayout.SOUTH);
        
        setContentPane(content);
        pack();
        setLocationRelativeTo(null);
    }
    
    public void setProgress(int value, String status) {
        progressBar.setValue(value);
        statusLabel.setText(status);
    }
    
    public void showSplash() {
        setVisible(true);
    }
    
    public void hideSplash() {
        setVisible(false);
        dispose();
    }
}
