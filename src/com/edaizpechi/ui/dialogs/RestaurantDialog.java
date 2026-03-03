package com.edaizpechi.ui.dialogs;

import com.edaizpechi.model.Restaurant;

import javax.swing.*;
import java.awt.*;

/**
 * Диалог добавления/редактирования ресторана
 */
public class RestaurantDialog extends JDialog {
    private JTextField nameField;
    private JTextField addressField;
    private JTextField cityField;
    private JTextField phoneField;
    
    private Restaurant restaurant;
    private boolean confirmed = false;
    
    public RestaurantDialog(JFrame parent, String title, Restaurant restaurant) {
        super(parent, title, true);
        this.restaurant = restaurant;
        
        initializeComponents();
        setupLayout();
        loadData();
        
        setSize(450, 250);
        setLocationRelativeTo(parent);
    }
    
    private void initializeComponents() {
        nameField = new JTextField(20);
        addressField = new JTextField(30);
        cityField = new JTextField(20);
        phoneField = new JTextField(20);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Основная панель с полями
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Название:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Город:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(cityField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Адрес:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(addressField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Телефон:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(phoneField, gbc);
        
        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Отмена");
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Обработчики событий
        okButton.addActionListener(e -> {
            if (validateAndSave()) {
                confirmed = true;
                dispose();
            }
        });
        
        cancelButton.addActionListener(e -> dispose());
        
        // Enter для подтверждения
        getRootPane().setDefaultButton(okButton);
    }
    
    private void loadData() {
        if (restaurant != null) {
            nameField.setText(restaurant.getName());
            addressField.setText(restaurant.getAddress());
            cityField.setText(restaurant.getCity());
            phoneField.setText(restaurant.getPhone());
        }
    }
    
    private boolean validateAndSave() {
        // Валидация полей
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите название ресторана!");
            nameField.requestFocus();
            return false;
        }
        
        String city = cityField.getText().trim();
        if (city.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите город!");
            cityField.requestFocus();
            return false;
        }
        
        String address = addressField.getText().trim();
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите адрес!");
            addressField.requestFocus();
            return false;
        }
        
        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите телефон!");
            phoneField.requestFocus();
            return false;
        }
        
        // Создание или обновление объекта ресторана
        if (restaurant == null) {
            restaurant = new Restaurant();
        }
        
        restaurant.setName(name);
        restaurant.setCity(city);
        restaurant.setAddress(address);
        restaurant.setPhone(phone);
        
        return true;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public Restaurant getRestaurant() {
        return restaurant;
    }
}
