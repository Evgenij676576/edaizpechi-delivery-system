package com.edaizpechi.ui.panels;

import com.edaizpechi.model.Dish;
import com.edaizpechi.service.MenuService;
import com.edaizpechi.ui.dialogs.DishDialog;
import com.edaizpechi.ui.components.StyledButton;
import com.edaizpechi.ui.components.StyledPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Панель управления меню
 */
public class MenuPanel extends JPanel {
    private final MenuService menuService;
    
    private JTable dishesTable;
    private DefaultTableModel tableModel;
    private StyledButton addDishButton;
    private StyledButton editDishButton;
    private StyledButton toggleAvailabilityButton;
    private JComboBox<String> categoryFilter;
    private JTextField searchField;
    private JLabel totalDishesLabel;
    private JLabel availableDishesLabel;
    
    public MenuPanel(MenuService menuService) {
        this.menuService = menuService;
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        updateCategoryFilter();
        refreshData();
    }
    
    private void initializeComponents() {
        // Таблица блюд
        String[] columnNames = {"ID", "Название", "Категория", "Цена", "Доступно", "Описание"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 4) return Boolean.class;
                return String.class;
            }
        };
        
        dishesTable = new JTable(tableModel);
        dishesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dishesTable.getTableHeader().setReorderingAllowed(false);
        dishesTable.setRowHeight(30);
        dishesTable.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        dishesTable.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        dishesTable.setSelectionBackground(new Color(230, 126, 34, 50));
        dishesTable.setSelectionForeground(Color.BLACK);
        dishesTable.setGridColor(new Color(220, 220, 220));
        
        // Цветное выделение строк
        dishesTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));
                }
                
                return c;
            }
        });
        
        // Настройка ширины колонок
        dishesTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        dishesTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        dishesTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        dishesTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        dishesTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        dishesTable.getColumnModel().getColumn(5).setPreferredWidth(300);
        
        // Кнопки
        addDishButton = StyledButton.createSuccessButton("➕ Добавить блюдо");
        editDishButton = StyledButton.createWarningButton("✏️ Редактировать");
        toggleAvailabilityButton = StyledButton.createInfoButton("🔄 Изменить доступность");
        
        addDishButton.setPreferredSize(new Dimension(170, 35));
        editDishButton.setPreferredSize(new Dimension(160, 35));
        toggleAvailabilityButton.setPreferredSize(new Dimension(200, 35));
        
        // Фильтры и поиск
        categoryFilter = new JComboBox<>();
        categoryFilter.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        categoryFilter.setPreferredSize(new Dimension(150, 30));
        
        searchField = new JTextField(15);
        searchField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(200, 30));
        
        // Метки статистики
        totalDishesLabel = new JLabel("🍽️ Всего блюд: 0");
        availableDishesLabel = new JLabel("✅ Доступно: 0");
        totalDishesLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        availableDishesLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        totalDishesLabel.setForeground(new Color(52, 73, 94));
        availableDishesLabel.setForeground(new Color(46, 204, 113));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Верхняя панель с кнопками и фильтрами
        StyledPanel topPanel = new StyledPanel(new BorderLayout(10, 10));
        topPanel.setBackground(Color.WHITE);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addDishButton);
        buttonPanel.add(editDishButton);
        buttonPanel.add(toggleAvailabilityButton);
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        filterPanel.setOpaque(false);
        JLabel searchLabel = new JLabel("🔍 Поиск:");
        searchLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        filterPanel.add(searchLabel);
        filterPanel.add(searchField);
        filterPanel.add(Box.createHorizontalStrut(10));
        JLabel categoryLabel = new JLabel("📂 Категория:");
        categoryLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        filterPanel.add(categoryLabel);
        filterPanel.add(categoryFilter);
        
        topPanel.add(buttonPanel, BorderLayout.WEST);
        topPanel.add(filterPanel, BorderLayout.EAST);
        
        // Центральная панель с таблицей
        StyledPanel centerPanel = new StyledPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(dishesTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Нижняя панель со статистикой
        StyledPanel bottomPanel = new StyledPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(totalDishesLabel);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(availableDishesLabel);
        
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        addDishButton.addActionListener(e -> showAddDishDialog());
        
        editDishButton.addActionListener(e -> showEditDishDialog());
        
        toggleAvailabilityButton.addActionListener(e -> toggleDishAvailability());
        
        categoryFilter.addActionListener(e -> refreshData());
        
        // Поиск по мере ввода
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshData(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshData(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshData(); }
        });
        
        // Двойной клик для редактирования
        dishesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showEditDishDialog();
                }
            }
        });
        
        // Обновление состояния кнопок при выборе строки
        dishesTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = dishesTable.getSelectedRow() != -1;
            editDishButton.setEnabled(hasSelection);
            toggleAvailabilityButton.setEnabled(hasSelection);
        });
    }
    
    private void showAddDishDialog() {
        DishDialog dialog = new DishDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            "Добавить блюдо",
            null
        );
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            Dish newDish = dialog.getDish();
            menuService.addDish(
                newDish.getDishName(),
                newDish.getCategory(),
                newDish.getPrice(),
                newDish.getDescription()
            );
            updateCategoryFilter();
            refreshData();
            JOptionPane.showMessageDialog(this, "Блюдо добавлено!");
        }
    }
    
    private void showEditDishDialog() {
        int selectedRow = dishesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите блюдо для редактирования!");
            return;
        }
        
        int dishId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Dish dish = menuService.getDishById(dishId);
        
        if (dish != null) {
            DishDialog dialog = new DishDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                "Редактировать блюдо",
                dish
            );
            dialog.setVisible(true);
            
            if (dialog.isConfirmed()) {
                Dish updatedDish = dialog.getDish();
                dish.setDishName(updatedDish.getDishName());
                dish.setCategory(updatedDish.getCategory());
                dish.setPrice(updatedDish.getPrice());
                dish.setDescription(updatedDish.getDescription());
                
                updateCategoryFilter();
                refreshData();
                JOptionPane.showMessageDialog(this, "Блюдо обновлено!");
            }
        }
    }
    
    private void toggleDishAvailability() {
        int selectedRow = dishesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите блюдо!");
            return;
        }
        
        int dishId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Dish dish = menuService.getDishById(dishId);
        
        if (dish != null) {
            boolean newAvailability = !dish.isAvailable();
            menuService.setDishAvailability(dishId, newAvailability);
            refreshData();
            
            String message = newAvailability ? "Блюдо сделано доступным" : "Блюдо сделано недоступным";
            JOptionPane.showMessageDialog(this, message);
        }
    }
    
    private void updateCategoryFilter() {
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        
        // Отключаем слушатели событий временно
        var listeners = categoryFilter.getActionListeners();
        for (var listener : listeners) {
            categoryFilter.removeActionListener(listener);
        }
        
        categoryFilter.removeAllItems();
        categoryFilter.addItem("Все категории");
        
        Set<String> categories = menuService.getCategories();
        for (String category : categories) {
            categoryFilter.addItem(category);
        }
        
        // Восстанавливаем выбранную категорию если возможно
        if (selectedCategory != null && categories.contains(selectedCategory)) {
            categoryFilter.setSelectedItem(selectedCategory);
        } else {
            categoryFilter.setSelectedIndex(0);
        }
        
        // Включаем слушатели событий обратно
        for (var listener : listeners) {
            categoryFilter.addActionListener(listener);
        }
    }
    
    public void refreshData() {
        // Очистка таблицы
        tableModel.setRowCount(0);
        
        // Получение блюд с учетом фильтров
        List<Dish> dishes;
        String searchText = searchField.getText().trim();
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        
        if (!searchText.isEmpty()) {
            dishes = menuService.searchDishes(searchText);
        } else if (selectedCategory != null && !"Все категории".equals(selectedCategory)) {
            dishes = menuService.getDishesByCategory(selectedCategory);
        } else {
            dishes = menuService.getAllDishes();
        }
        
        // Заполнение таблицы
        for (Dish dish : dishes) {
            Object[] row = {
                dish.getDishId(),
                dish.getDishName(),
                dish.getCategory(),
                dish.getPrice() + " ₽",
                dish.isAvailable(),
                dish.getDescription()
            };
            
            tableModel.addRow(row);
        }
        
        // Обновление статистики
        List<Dish> allDishes = menuService.getAllDishes();
        List<Dish> availableDishes = menuService.getAvailableDishes();
        
        totalDishesLabel.setText("🍽️ Всего блюд: " + allDishes.size());
        availableDishesLabel.setText("✅ Доступно: " + availableDishes.size());
        
        // Сброс выделения
        dishesTable.clearSelection();
        editDishButton.setEnabled(false);
        toggleAvailabilityButton.setEnabled(false);
    }
}