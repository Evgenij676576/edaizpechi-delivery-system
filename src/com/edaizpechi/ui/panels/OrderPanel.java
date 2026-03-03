package com.edaizpechi.ui.panels;

import com.edaizpechi.model.*;
import com.edaizpechi.service.*;
import com.edaizpechi.ui.dialogs.NewOrderDialog;
import com.edaizpechi.ui.dialogs.OrderDetailsDialog;
import com.edaizpechi.ui.components.StyledButton;
import com.edaizpechi.ui.components.StyledPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Панель управления заказами
 */
public class OrderPanel extends JPanel {
    private final MenuService menuService;
    private final OrderService orderService;
    private final DeliveryService deliveryService;
    private PromotionService promotionService;
    
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private StyledButton newOrderButton;
    private StyledButton viewDetailsButton;
    private StyledButton updateStatusButton;
    private StyledButton cancelOrderButton;
    private JComboBox<String> statusFilter;
    private JLabel totalOrdersLabel;
    private JLabel todayOrdersLabel;
    
    public OrderPanel(MenuService menuService, OrderService orderService, DeliveryService deliveryService) {
        this.menuService = menuService;
        this.orderService = orderService;
        this.deliveryService = deliveryService;
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        refreshData();
    }
    
    private void initializeComponents() {
        // Таблица заказов
        String[] columnNames = {"№ Заказа", "Клиент", "Дата", "Сумма", "Статус", "Адрес"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ordersTable = new JTable(tableModel);
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.getTableHeader().setReorderingAllowed(false);
        ordersTable.setRowHeight(30);
        ordersTable.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        ordersTable.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        ordersTable.setSelectionBackground(new Color(52, 152, 219, 50));
        ordersTable.setSelectionForeground(Color.BLACK);
        ordersTable.setGridColor(new Color(220, 220, 220));
        
        // Цветное выделение статусов
        ordersTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (column == 4 && !isSelected) { // Колонка статуса
                    String status = value.toString();
                    switch (status) {
                        case "ПРИНЯТ" -> c.setBackground(new Color(52, 152, 219, 30));
                        case "ГОТОВИТСЯ" -> c.setBackground(new Color(230, 126, 34, 30));
                        case "В_ДОСТАВКЕ" -> c.setBackground(new Color(155, 89, 182, 30));
                        case "ВЫПОЛНЕН" -> c.setBackground(new Color(46, 204, 113, 30));
                        case "ОТМЕНЕН" -> c.setBackground(new Color(231, 76, 60, 30));
                        default -> c.setBackground(Color.WHITE);
                    }
                } else if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));
                }
                
                return c;
            }
        });
        
        // Настройка ширины колонок
        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        ordersTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(200);
        
        // Кнопки
        newOrderButton = StyledButton.createSuccessButton("➕ Новый заказ");
        viewDetailsButton = StyledButton.createPrimaryButton("👁 Подробности");
        updateStatusButton = StyledButton.createInfoButton("🔄 Изменить статус");
        cancelOrderButton = StyledButton.createDangerButton("❌ Отменить");
        
        newOrderButton.setPreferredSize(new Dimension(150, 35));
        viewDetailsButton.setPreferredSize(new Dimension(150, 35));
        updateStatusButton.setPreferredSize(new Dimension(170, 35));
        cancelOrderButton.setPreferredSize(new Dimension(130, 35));
        
        // Фильтр по статусу
        statusFilter = new JComboBox<>(new String[]{
            "Все заказы", "ПРИНЯТ", "ГОТОВИТСЯ", "В_ДОСТАВКЕ", "ВЫПОЛНЕН", "ОТМЕНЕН"
        });
        statusFilter.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        statusFilter.setPreferredSize(new Dimension(150, 30));
        
        // Метки статистики
        totalOrdersLabel = new JLabel("📊 Всего заказов: 0");
        todayOrdersLabel = new JLabel("📅 За сегодня: 0");
        totalOrdersLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        todayOrdersLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        totalOrdersLabel.setForeground(new Color(52, 73, 94));
        todayOrdersLabel.setForeground(new Color(52, 152, 219));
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
        buttonPanel.add(newOrderButton);
        buttonPanel.add(viewDetailsButton);
        buttonPanel.add(updateStatusButton);
        buttonPanel.add(cancelOrderButton);
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        filterPanel.setOpaque(false);
        JLabel filterLabel = new JLabel("🔍 Фильтр:");
        filterLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        filterPanel.add(filterLabel);
        filterPanel.add(statusFilter);
        
        topPanel.add(buttonPanel, BorderLayout.WEST);
        topPanel.add(filterPanel, BorderLayout.EAST);
        
        // Центральная панель с таблицей
        StyledPanel centerPanel = new StyledPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(ordersTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Нижняя панель со статистикой
        StyledPanel bottomPanel = new StyledPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(totalOrdersLabel);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(todayOrdersLabel);
        
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        newOrderButton.addActionListener(e -> showNewOrderDialog());
        
        viewDetailsButton.addActionListener(e -> showOrderDetails());
        
        updateStatusButton.addActionListener(e -> updateOrderStatus());
        
        cancelOrderButton.addActionListener(e -> cancelOrder());
        
        statusFilter.addActionListener(e -> refreshData());
        
        // Двойной клик по таблице для просмотра деталей
        ordersTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showOrderDetails();
                }
            }
        });
        
        // Обновление состояния кнопок при выборе строки
        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = ordersTable.getSelectedRow() != -1;
            viewDetailsButton.setEnabled(hasSelection);
            updateStatusButton.setEnabled(hasSelection);
            cancelOrderButton.setEnabled(hasSelection);
        });
    }
    
    private void showNewOrderDialog() {
        NewOrderDialog dialog = new NewOrderDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            menuService, orderService, deliveryService, promotionService
        );
        dialog.setVisible(true);
        
        if (dialog.isOrderCreated()) {
            refreshData();
        }
    }
    
    public void setPromotionService(PromotionService promotionService) {
        this.promotionService = promotionService;
    }
    
    private void showOrderDetails() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите заказ для просмотра деталей!");
            return;
        }
        
        int orderId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Order order = orderService.getOrderById(orderId);
        
        if (order != null) {
            OrderDetailsDialog dialog = new OrderDetailsDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                order, orderService, deliveryService
            );
            dialog.setVisible(true);
            
            if (dialog.isOrderUpdated()) {
                refreshData();
            }
        }
    }
    
    private void updateOrderStatus() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите заказ для изменения статуса!");
            return;
        }
        
        int orderId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Order order = orderService.getOrderById(orderId);
        
        if (order == null) return;
        
        String[] statuses = {"ПРИНЯТ", "ГОТОВИТСЯ", "В_ДОСТАВКЕ", "ВЫПОЛНЕН", "ОТМЕНЕН"};
        String selectedStatus = (String) JOptionPane.showInputDialog(
            this,
            "Выберите новый статус:",
            "Изменение статуса заказа №" + orderId,
            JOptionPane.QUESTION_MESSAGE,
            null,
            statuses,
            order.getStatus().toString()
        );
        
        if (selectedStatus != null) {
            try {
                Order.OrderStatus newStatus = Order.OrderStatus.valueOf(selectedStatus);
                
                orderService.updateOrderStatus(orderId, newStatus);
                
                JOptionPane.showMessageDialog(this, "Статус заказа обновлен!"); 
                
                refreshData();
                
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, "Ошибка при обновлении статуса!");
            }
        }
    }
    
    private void cancelOrder() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите заказ для отмены!");
            return;
        }
        
        int orderId = (Integer) tableModel.getValueAt(selectedRow, 0);
        
        int option = JOptionPane.showConfirmDialog(
            this,
            "Вы действительно хотите отменить заказ №" + orderId + "?",
            "Подтверждение отмены",
            JOptionPane.YES_NO_OPTION
        );
        
        if (option == JOptionPane.YES_OPTION) {
            orderService.cancelOrder(orderId);
            refreshData();
            JOptionPane.showMessageDialog(this, "Заказ отменен!");
        }
    }
    
    public void refreshData() {
        // Очистка таблицы
        tableModel.setRowCount(0);
        
        // Получение заказов с учетом фильтра
        List<Order> orders;
        String selectedFilter = (String) statusFilter.getSelectedItem();
        
        if ("Все заказы".equals(selectedFilter)) {
            orders = orderService.getAllOrders();
        } else {
            try {
                Order.OrderStatus status = Order.OrderStatus.valueOf(selectedFilter);
                orders = orderService.getOrdersByStatus(status);
            } catch (IllegalArgumentException e) {
                orders = orderService.getAllOrders();
            }
        }
        
        // Заполнение таблицы
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        
        for (Order order : orders) {
            Client client = orderService.getClientById(order.getClientId());
            String clientName = client != null ? client.getFullName() : "Неизвестен";
            
            Object[] row = {
                order.getOrderId(),
                clientName,
                order.getOrderDate().format(formatter),
                order.getTotalAmount() + " ₽",
                order.getStatus().toString(),
                order.getDeliveryAddress()
            };
            
            tableModel.addRow(row);
        }
        
        // Обновление статистики
        List<Order> allOrders = orderService.getAllOrders();
        List<Order> todayOrders = orderService.getTodayOrders();
        
        totalOrdersLabel.setText("📊 Всего заказов: " + allOrders.size());
        todayOrdersLabel.setText("📅 За сегодня: " + todayOrders.size());
        
        // Сброс выделения
        ordersTable.clearSelection();
        viewDetailsButton.setEnabled(false);
        updateStatusButton.setEnabled(false);
        cancelOrderButton.setEnabled(false);
    }
}