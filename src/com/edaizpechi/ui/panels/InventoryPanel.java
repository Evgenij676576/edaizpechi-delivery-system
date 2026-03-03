package com.edaizpechi.ui.panels;

import com.edaizpechi.model.Ingredient;
import com.edaizpechi.service.InventoryService;
import com.edaizpechi.ui.components.StyledButton;
import com.edaizpechi.ui.components.StyledPanel;
import com.edaizpechi.ui.components.NotificationPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Панель управления складом ингредиентов
 */
public class InventoryPanel extends JPanel {
    private final InventoryService inventoryService;
    
    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private StyledButton addButton;
    private StyledButton editButton;
    private StyledButton deleteButton;
    private StyledButton restockButton;
    private JLabel lowStockLabel;
    private JLabel expiringLabel;
    
    public InventoryPanel(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        refreshData();
    }
    
    private void initializeComponents() {
        // Таблица ингредиентов
        String[] columnNames = {"ID", "Название", "Количество", "Ед.изм.", "Мин.остаток", "Цена", "Срок годности", "Статус"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        inventoryTable = new JTable(tableModel);
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTable.setRowHeight(30);
        inventoryTable.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        
        // Цветное выделение статусов
        inventoryTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (column == 7 && !isSelected) {
                    String status = value.toString();
                    if (status.contains("Мало")) {
                        c.setBackground(new Color(230, 126, 34, 30));
                    } else if (status.contains("Истекает")) {
                        c.setBackground(new Color(231, 76, 60, 30));
                    } else if (status.contains("Истек")) {
                        c.setBackground(new Color(192, 57, 43, 50));
                    } else {
                        c.setBackground(new Color(46, 204, 113, 30));
                    }
                } else if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));
                }
                
                return c;
            }
        });
        
        // Кнопки
        addButton = StyledButton.createSuccessButton("➕ Добавить");
        editButton = StyledButton.createPrimaryButton("✏️ Изменить");
        deleteButton = StyledButton.createDangerButton("🗑️ Удалить");
        restockButton = StyledButton.createInfoButton("📦 Пополнить");
        
        addButton.setPreferredSize(new Dimension(130, 35));
        editButton.setPreferredSize(new Dimension(130, 35));
        deleteButton.setPreferredSize(new Dimension(130, 35));
        restockButton.setPreferredSize(new Dimension(130, 35));
        
        // Метки статистики
        lowStockLabel = new JLabel("⚠️ Мало на складе: 0");
        expiringLabel = new JLabel("⏰ Истекает срок: 0");
        lowStockLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        expiringLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        lowStockLabel.setForeground(new Color(230, 126, 34));
        expiringLabel.setForeground(new Color(231, 76, 60));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Верхняя панель
        StyledPanel topPanel = new StyledPanel(new BorderLayout(10, 10));
        topPanel.setBackground(Color.WHITE);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(restockButton);
        
        topPanel.add(buttonPanel, BorderLayout.WEST);
        
        // Центральная панель
        StyledPanel centerPanel = new StyledPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);
        
        // Нижняя панель
        StyledPanel bottomPanel = new StyledPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(lowStockLabel);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(expiringLabel);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        addButton.addActionListener(e -> addIngredient());
        editButton.addActionListener(e -> editIngredient());
        deleteButton.addActionListener(e -> deleteIngredient());
        restockButton.addActionListener(e -> restockIngredient());
        
        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = inventoryTable.getSelectedRow() != -1;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
            restockButton.setEnabled(hasSelection);
        });
    }
    
    private void addIngredient() {
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        JTextField nameField = new JTextField();
        JTextField quantityField = new JTextField("0");
        JTextField unitField = new JTextField("кг");
        JTextField minQuantityField = new JTextField("10");
        JTextField priceField = new JTextField("0");
        JTextField supplierField = new JTextField();
        
        panel.add(new JLabel("Название:"));
        panel.add(nameField);
        panel.add(new JLabel("Количество:"));
        panel.add(quantityField);
        panel.add(new JLabel("Единица измерения:"));
        panel.add(unitField);
        panel.add(new JLabel("Мин. остаток:"));
        panel.add(minQuantityField);
        panel.add(new JLabel("Цена за единицу:"));
        panel.add(priceField);
        panel.add(new JLabel("Поставщик:"));
        panel.add(supplierField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Добавить ингредиент", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                BigDecimal quantity = new BigDecimal(quantityField.getText());
                String unit = unitField.getText().trim();
                BigDecimal minQuantity = new BigDecimal(minQuantityField.getText());
                BigDecimal price = new BigDecimal(priceField.getText());
                String supplier = supplierField.getText().trim();
                
                inventoryService.addIngredient(name, unit, quantity, minQuantity, price, supplier);
                refreshData();
                
                if (parentFrame != null) {
                    NotificationPanel.showSuccess(parentFrame, "Ингредиент добавлен");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Неверный формат числа!");
            }
        }
    }
    
    private void editIngredient() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        Ingredient ingredient = inventoryService.getIngredientById(id);
        if (ingredient == null) return;
        
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        JTextField nameField = new JTextField(ingredient.getName());
        JTextField quantityField = new JTextField(ingredient.getQuantity().toString());
        JTextField unitField = new JTextField(ingredient.getUnit());
        JTextField minQuantityField = new JTextField(ingredient.getMinQuantity().toString());
        JTextField priceField = new JTextField(ingredient.getPrice().toString());
        JTextField supplierField = new JTextField(ingredient.getSupplier() != null ? ingredient.getSupplier() : "");
        
        panel.add(new JLabel("Название:"));
        panel.add(nameField);
        panel.add(new JLabel("Количество:"));
        panel.add(quantityField);
        panel.add(new JLabel("Единица измерения:"));
        panel.add(unitField);
        panel.add(new JLabel("Мин. остаток:"));
        panel.add(minQuantityField);
        panel.add(new JLabel("Цена за единицу:"));
        panel.add(priceField);
        panel.add(new JLabel("Поставщик:"));
        panel.add(supplierField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Изменить ингредиент", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                ingredient.setName(nameField.getText().trim());
                ingredient.setQuantity(new BigDecimal(quantityField.getText()));
                ingredient.setUnit(unitField.getText().trim());
                ingredient.setMinQuantity(new BigDecimal(minQuantityField.getText()));
                ingredient.setPrice(new BigDecimal(priceField.getText()));
                ingredient.setSupplier(supplierField.getText().trim());
                
                refreshData();
                
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                if (parentFrame != null) {
                    NotificationPanel.showSuccess(parentFrame, "Ингредиент обновлен");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Неверный формат числа!");
            }
        }
    }
    
    private void deleteIngredient() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        
        int option = JOptionPane.showConfirmDialog(this, 
            "Удалить ингредиент?", "Подтверждение", JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            inventoryService.deleteIngredient(id);
            refreshData();
            
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (parentFrame != null) {
                NotificationPanel.showSuccess(parentFrame, "Ингредиент удален");
            }
        }
    }
    
    private void restockIngredient() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        Ingredient ingredient = inventoryService.getIngredientById(id);
        if (ingredient == null) return;
        
        String input = JOptionPane.showInputDialog(this, 
            "Введите количество для пополнения (" + ingredient.getUnit() + "):", 
            "Пополнение склада", JOptionPane.QUESTION_MESSAGE);
        
        if (input != null && !input.trim().isEmpty()) {
            try {
                BigDecimal amount = new BigDecimal(input);
                inventoryService.restockIngredient(id, amount);
                refreshData();
                
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                if (parentFrame != null) {
                    NotificationPanel.showSuccess(parentFrame, "Склад пополнен");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Неверный формат числа!");
            }
        }
    }
    
    public void refreshData() {
        tableModel.setRowCount(0);
        
        List<Ingredient> ingredients = inventoryService.getAllIngredients();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        
        int lowStockCount = 0;
        int expiringCount = 0;
        
        for (Ingredient ing : ingredients) {
            String status = "✓ В наличии";
            if (ing.isExpired()) {
                status = "❌ Истек срок";
                expiringCount++;
            } else if (ing.isExpiringSoon()) {
                status = "⏰ Истекает срок";
                expiringCount++;
            } else if (ing.isLowStock()) {
                status = "⚠️ Мало на складе";
                lowStockCount++;
            }
            
            String expiryDate = ing.getExpiryDate() != null ? 
                ing.getExpiryDate().format(formatter) : "-";
            
            Object[] row = {
                ing.getIngredientId(),
                ing.getName(),
                ing.getQuantity(),
                ing.getUnit(),
                ing.getMinQuantity(),
                ing.getPrice() + " ₽",
                expiryDate,
                status
            };
            
            tableModel.addRow(row);
        }
        
        lowStockLabel.setText("⚠️ Мало на складе: " + lowStockCount);
        expiringLabel.setText("⏰ Истекает срок: " + expiringCount);
        
        inventoryTable.clearSelection();
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
        restockButton.setEnabled(false);
    }
}
