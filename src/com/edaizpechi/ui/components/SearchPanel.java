package com.edaizpechi.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Панель глобального поиска
 */
public class SearchPanel extends JPanel {
    private JTextField searchField;
    private JButton searchButton;
    private JButton closeButton;
    private SearchListener searchListener;
    
    public interface SearchListener {
        void onSearch(String query);
    }
    
    public SearchPanel() {
        setLayout(new BorderLayout(10, 0));
        setBackground(new Color(255, 255, 255, 250));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(52, 152, 219)),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        // Поле поиска
        searchField = new JTextField();
        searchField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        // Placeholder
        searchField.setForeground(Color.GRAY);
        searchField.setText("Поиск по заказам, клиентам, блюдам...");
        
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Поиск по заказам, клиентам, блюдам...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setForeground(Color.GRAY);
                    searchField.setText("Поиск по заказам, клиентам, блюдам...");
                }
            }
        });
        
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performSearch();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    setVisible(false);
                }
            }
        });
        
        // Кнопка поиска
        searchButton = new JButton("🔍 Найти");
        searchButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        searchButton.setBackground(new Color(52, 152, 219));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.setBorderPainted(false);
        searchButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchButton.setPreferredSize(new Dimension(120, 40));
        
        searchButton.addActionListener(e -> performSearch());
        
        // Кнопка закрытия
        closeButton = new JButton("✕");
        closeButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        closeButton.setBackground(new Color(231, 76, 60));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.setBorderPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(45, 40));
        
        closeButton.addActionListener(e -> setVisible(false));
        
        // Панель кнопок
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonsPanel.setOpaque(false);
        buttonsPanel.add(searchButton);
        buttonsPanel.add(closeButton);
        
        add(searchField, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.EAST);
        
        setVisible(false);
    }
    
    private void performSearch() {
        String query = searchField.getText();
        if (!query.isEmpty() && !query.equals("Поиск по заказам, клиентам, блюдам...")) {
            if (searchListener != null) {
                searchListener.onSearch(query);
            }
        }
    }
    
    public void setSearchListener(SearchListener listener) {
        this.searchListener = listener;
    }
    
    public void showSearch() {
        setVisible(true);
        searchField.requestFocus();
        searchField.selectAll();
    }
    
    public void hideSearch() {
        setVisible(false);
    }
}
