package com.edaizpechi.ui.panels;

import com.edaizpechi.model.Restaurant;
import com.edaizpechi.service.RestaurantService;
import com.edaizpechi.ui.dialogs.RestaurantDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Панель управления ресторанами
 */
public class RestaurantPanel extends JPanel {
    private final RestaurantService restaurantService;
    
    private JTable restaurantsTable;
    private DefaultTableModel tableModel;
    private JButton addRestaurantButton;
    private JButton editRestaurantButton;
    private JButton deleteRestaurantButton;
    private JLabel totalRestaurantsLabel;
    
    public RestaurantPanel(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        refreshData();
    }
    
    private void initializeComponents() {
        // Таблица ресторанов
        String[] columnNames = {"ID", "Название", "Город", "Адрес", "Телефон"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        restaurantsTable = new JTable(tableModel);
        restaurantsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        restaurantsTable.getTableHeader().setReorderingAllowed(false);
        
        // Настройка ширины колонок
        restaurantsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        restaurantsTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        restaurantsTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        restaurantsTable.getColumnModel().getColumn(3).setPreferredWidth(250);
        restaurantsTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        
        // Кнопки
        addRestaurantButton = new JButton("Добавить ресторан");
        editRestaurantButton = new JButton("Редактировать");
        deleteRestaurantButton = new JButton("Удалить");
        
        // Метки статистики
        totalRestaurantsLabel = new JLabel("Всего ресторанов: 0");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Верхняя панель с кнопками
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(addRestaurantButton);
        topPanel.add(editRestaurantButton);
        topPanel.add(deleteRestaurantButton);
        
        // Центральная панель с таблицей
        JScrollPane scrollPane = new JScrollPane(restaurantsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Рестораны"));
        
        // Нижняя панель со статистикой
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.add(totalRestaurantsLabel);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        addRestaurantButton.addActionListener(e -> showAddRestaurantDialog());
        
        editRestaurantButton.addActionListener(e -> showEditRestaurantDialog());
        
        deleteRestaurantButton.addActionListener(e -> deleteRestaurant());
        
        // Двойной клик для редактирования
        restaurantsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showEditRestaurantDialog();
                }
            }
        });
        
        // Обновление состояния кнопок при выборе строки
        restaurantsTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = restaurantsTable.getSelectedRow() != -1;
            editRestaurantButton.setEnabled(hasSelection);
            deleteRestaurantButton.setEnabled(hasSelection);
        });
    }
    
    private void showAddRestaurantDialog() {
        RestaurantDialog dialog = new RestaurantDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            "Добавить ресторан",
            null
        );
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            Restaurant newRestaurant = dialog.getRestaurant();
            restaurantService.addRestaurant(
                newRestaurant.getName(),
                newRestaurant.getAddress(),
                newRestaurant.getCity(),
                newRestaurant.getPhone()
            );
            refreshData();
            JOptionPane.showMessageDialog(this, "Ресторан добавлен!");
        }
    }
    
    private void showEditRestaurantDialog() {
        int selectedRow = restaurantsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите ресторан для редактирования!");
            return;
        }
        
        int restaurantId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Restaurant restaurant = restaurantService.getRestaurantById(restaurantId);
        
        if (restaurant != null) {
            RestaurantDialog dialog = new RestaurantDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                "Редактировать ресторан",
                restaurant
            );
            dialog.setVisible(true);
            
            if (dialog.isConfirmed()) {
                Restaurant updatedRestaurant = dialog.getRestaurant();
                restaurant.setName(updatedRestaurant.getName());
                restaurant.setAddress(updatedRestaurant.getAddress());
                restaurant.setCity(updatedRestaurant.getCity());
                restaurant.setPhone(updatedRestaurant.getPhone());
                
                refreshData();
                JOptionPane.showMessageDialog(this, "Ресторан обновлен!");
            }
        }
    }
    
    private void deleteRestaurant() {
        int selectedRow = restaurantsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите ресторан для удаления!");
            return;
        }
        
        int restaurantId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String restaurantName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int option = JOptionPane.showConfirmDialog(
            this,
            "Вы действительно хотите удалить ресторан \"" + restaurantName + "\"?",
            "Подтверждение удаления",
            JOptionPane.YES_NO_OPTION
        );
        
        if (option == JOptionPane.YES_OPTION) {
            restaurantService.deleteRestaurant(restaurantId);
            refreshData();
            JOptionPane.showMessageDialog(this, "Ресторан удален!");
        }
    }
    
    public void refreshData() {
        // Очистка таблицы
        tableModel.setRowCount(0);
        
        // Получение ресторанов
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        
        // Заполнение таблицы
        for (Restaurant restaurant : restaurants) {
            Object[] row = {
                restaurant.getRestaurantId(),
                restaurant.getName(),
                restaurant.getCity(),
                restaurant.getAddress(),
                restaurant.getPhone()
            };
            
            tableModel.addRow(row);
        }
        
        // Обновление статистики
        totalRestaurantsLabel.setText("Всего ресторанов: " + restaurants.size());
        
        // Сброс выделения
        restaurantsTable.clearSelection();
        editRestaurantButton.setEnabled(false);
        deleteRestaurantButton.setEnabled(false);
    }
}
