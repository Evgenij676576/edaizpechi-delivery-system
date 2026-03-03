package com.edaizpechi.ui.dialogs;

import com.edaizpechi.model.Client;

import javax.swing.*;
import java.awt.*;

/**
 * Диалог добавления/редактирования клиента
 */
public class ClientDialog extends JDialog {
    private JTextField familyField;
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField addressField;
    private JTextField emailField;
    
    private Client client;
    private boolean confirmed = false;
    
    public ClientDialog(JFrame parent, String title, Client client) {
        super(parent, title, true);
        this.client = client;
        
        initializeComponents();
        setupLayout();
        loadData();
        
        setSize(450, 300);
        setLocationRelativeTo(parent);
    }
    
    private void initializeComponents() {
        familyField = new JTextField(20);
        nameField = new JTextField(20);
        phoneField = new JTextField(20);
        addressField = new JTextField(30);
        emailField = new JTextField(20);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Основная панель с полями
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Фамилия:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(familyField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Имя:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Телефон:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(phoneField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Адрес:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(addressField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(emailField, gbc);
        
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
        if (client != null) {
            familyField.setText(client.getFamily());
            nameField.setText(client.getName());
            phoneField.setText(client.getPhone());
            addressField.setText(client.getAddress());
            emailField.setText(client.getEmail());
        }
    }
    
    private boolean validateAndSave() {
        // Валидация полей
        String family = familyField.getText().trim();
        if (family.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите фамилию!");
            familyField.requestFocus();
            return false;
        }
        
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите имя!");
            nameField.requestFocus();
            return false;
        }
        
        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите телефон!");
            phoneField.requestFocus();
            return false;
        }
        
        String address = addressField.getText().trim();
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите адрес!");
            addressField.requestFocus();
            return false;
        }
        
        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите email!");
            emailField.requestFocus();
            return false;
        }
        
        // Простая валидация email
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Введите корректный email!");
            emailField.requestFocus();
            return false;
        }
        
        // Создание или обновление объекта клиента
        if (client == null) {
            client = new Client();
        }
        
        client.setFamily(family);
        client.setName(name);
        client.setPhone(phone);
        client.setAddress(address);
        client.setEmail(email);
        
        return true;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public Client getClient() {
        return client;
    }
}