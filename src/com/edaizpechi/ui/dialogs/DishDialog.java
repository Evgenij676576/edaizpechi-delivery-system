package com.edaizpechi.ui.dialogs;

import com.edaizpechi.model.Dish;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

/**
 * Диалог добавления/редактирования блюда
 */
public class DishDialog extends JDialog {
    private JTextField nameField;
    private JTextField categoryField;
    private JTextField priceField;
    private JTextArea descriptionArea;
    private JCheckBox availableCheckBox;
    
    private Dish dish;
    private boolean confirmed = false;
    
    public DishDialog(JFrame parent, String title, Dish dish) {
        super(parent, title, true);
        this.dish = dish;
        
        initializeComponents();
        setupLayout();
        loadData();
        
        setSize(400, 350);
        setLocationRelativeTo(parent);
    }
    
    private void initializeComponents() {
        nameField = new JTextField(20);
        categoryField = new JTextField(20);
        priceField = new JTextField(20);
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        availableCheckBox = new JCheckBox("Доступно для заказа", true);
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
        mainPanel.add(new JLabel("Категория:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(categoryField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Цена (₽):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(priceField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Описание:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        mainPanel.add(new JScrollPane(descriptionArea), gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0; gbc.weighty = 0;
        mainPanel.add(availableCheckBox, gbc);
        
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
        if (dish != null) {
            nameField.setText(dish.getDishName());
            categoryField.setText(dish.getCategory());
            priceField.setText(dish.getPrice().toString());
            descriptionArea.setText(dish.getDescription());
            availableCheckBox.setSelected(dish.isAvailable());
        }
    }
    
    private boolean validateAndSave() {
        // Валидация полей
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите название блюда!");
            nameField.requestFocus();
            return false;
        }
        
        String category = categoryField.getText().trim();
        if (category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите категорию!");
            categoryField.requestFocus();
            return false;
        }
        
        String priceText = priceField.getText().trim();
        if (priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите цену!");
            priceField.requestFocus();
            return false;
        }
        
        BigDecimal price;
        try {
            price = new BigDecimal(priceText);
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Введите корректную цену!");
            priceField.requestFocus();
            return false;
        }
        
        String description = descriptionArea.getText().trim();
        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите описание блюда!");
            descriptionArea.requestFocus();
            return false;
        }
        
        // Создание или обновление объекта блюда
        if (dish == null) {
            dish = new Dish();
        }
        
        dish.setDishName(name);
        dish.setCategory(category);
        dish.setPrice(price);
        dish.setDescription(description);
        dish.setAvailable(availableCheckBox.isSelected());
        
        return true;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public Dish getDish() {
        return dish;
    }
}