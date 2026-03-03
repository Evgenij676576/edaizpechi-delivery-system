package com.edaizpechi.ui.dialogs;

import com.edaizpechi.model.*;
import com.edaizpechi.service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/**
 * Диалог просмотра деталей заказа
 */
public class OrderDetailsDialog extends JDialog {
    private final Order order;
    private final OrderService orderService;
    private final DeliveryService deliveryService;
    
    private JLabel orderIdLabel;
    private JLabel clientLabel;
    private JLabel dateLabel;
    private JLabel statusLabel;
    private JLabel addressLabel;
    private JLabel paymentLabel;
    private JLabel courierLabel;
    private JTable detailsTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    
    private boolean orderUpdated = false;
    
    public OrderDetailsDialog(JFrame parent, Order order, OrderService orderService, DeliveryService deliveryService) {
        super(parent, "Детали заказа №" + order.getOrderId(), true);
        this.order = order;
        this.orderService = orderService;
        this.deliveryService = deliveryService;
        
        initializeComponents();
        setupLayout();
        loadData();
        
        setSize(600, 500);
        setLocationRelativeTo(parent);
    }
    
    private void initializeComponents() {
        orderIdLabel = new JLabel();
        clientLabel = new JLabel();
        dateLabel = new JLabel();
        statusLabel = new JLabel();
        addressLabel = new JLabel();
        paymentLabel = new JLabel();
        courierLabel = new JLabel();
        totalLabel = new JLabel();
        
        // Таблица деталей заказа
        String[] columnNames = {"Блюдо", "Цена", "Количество", "Сумма"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        detailsTable = new JTable(tableModel);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Панель информации о заказе
        JPanel infoPanel = createInfoPanel();
        
        // Панель с составом заказа
        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.setBorder(BorderFactory.createTitledBorder("Состав заказа"));
        detailsPanel.add(new JScrollPane(detailsTable), BorderLayout.CENTER);
        
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        totalPanel.add(totalLabel);
        detailsPanel.add(totalPanel, BorderLayout.SOUTH);
        
        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton updateStatusButton = new JButton("Изменить статус");
        JButton closeButton = new JButton("Закрыть");
        
        buttonPanel.add(updateStatusButton);
        buttonPanel.add(closeButton);
        
        add(infoPanel, BorderLayout.NORTH);
        add(detailsPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Обработчики событий
        updateStatusButton.addActionListener(e -> updateOrderStatus());
        closeButton.addActionListener(e -> dispose());
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Информация о заказе"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("№ Заказа:"), gbc);
        gbc.gridx = 1;
        panel.add(orderIdLabel, gbc);
        
        gbc.gridx = 2; gbc.gridy = 0;
        panel.add(new JLabel("Дата:"), gbc);
        gbc.gridx = 3;
        panel.add(dateLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Клиент:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(clientLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Статус:"), gbc);
        gbc.gridx = 1;
        panel.add(statusLabel, gbc);
        
        gbc.gridx = 2; gbc.gridy = 2;
        panel.add(new JLabel("Оплата:"), gbc);
        gbc.gridx = 3;
        panel.add(paymentLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Адрес:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(addressLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Курьер:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(courierLabel, gbc);
        
        return panel;
    }
    
    private void loadData() {
        // Основная информация
        orderIdLabel.setText(String.valueOf(order.getOrderId()));
        dateLabel.setText(order.getOrderDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        statusLabel.setText(order.getStatus().toString());
        addressLabel.setText(order.getDeliveryAddress());
        paymentLabel.setText(order.getPaymentMethod().toString());
        totalLabel.setText("Итого: " + order.getTotalAmount() + " ₽");
        
        // Информация о клиенте
        Client client = orderService.getClientById(order.getClientId());
        if (client != null) {
            clientLabel.setText(client.getFullName() + " (" + client.getPhone() + ")");
        } else {
            clientLabel.setText("Неизвестен");
        }
        
        // Информация о курьере (через доставку)
        Delivery delivery = deliveryService.getDeliveryByOrderId(order.getOrderId());
        if (delivery != null) {
            courierLabel.setText("Курьер ID: " + delivery.getCourierId());
        } else {
            courierLabel.setText("Не назначен");
        }
        
        // Состав заказа
        for (OrderDetail detail : order.getOrderDetails()) {
            Object[] row = {
                detail.getDishName(),
                detail.getPriceAtOrder() + " ₽",
                detail.getQuantity(),
                detail.getSubtotal() + " ₽"
            };
            tableModel.addRow(row);
        }
        
        // Цветовое выделение статуса
        Color statusColor = getStatusColor(order.getStatus());
        statusLabel.setForeground(statusColor);
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
    }
    
    private Color getStatusColor(Order.OrderStatus status) {
        return switch (status) {
            case ПРИНЯТ -> new Color(52, 152, 219);      // Синий
            case ГОТОВИТСЯ -> new Color(230, 126, 34);    // Оранжевый
            case В_ДОСТАВКЕ -> new Color(155, 89, 182);   // Фиолетовый
            case ВЫПОЛНЕН -> new Color(46, 204, 113);     // Зеленый
            case ОТМЕНЕН -> new Color(231, 76, 60);       // Красный
        };
    }
    
    private void updateOrderStatus() {
        String[] statuses = {"ПРИНЯТ", "ГОТОВИТСЯ", "В_ДОСТАВКЕ", "ВЫПОЛНЕН", "ОТМЕНЕН"};
        String selectedStatus = (String) JOptionPane.showInputDialog(
            this,
            "Выберите новый статус:",
            "Изменение статуса заказа",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statuses,
            order.getStatus().toString()
        );
        
        if (selectedStatus != null && !selectedStatus.equals(order.getStatus().toString())) {
            try {
                Order.OrderStatus newStatus = Order.OrderStatus.valueOf(selectedStatus);
                
                orderService.updateOrderStatus(order.getOrderId(), newStatus);
                
                // Обновляем отображение
                statusLabel.setText(newStatus.toString());
                statusLabel.setForeground(getStatusColor(newStatus));
                
                JOptionPane.showMessageDialog(this, "Статус заказа обновлен!");
                
                orderUpdated = true;
                
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, "Ошибка при обновлении статуса!");
            }
        }
    }
    
    public boolean isOrderUpdated() {
        return orderUpdated;
    }
}