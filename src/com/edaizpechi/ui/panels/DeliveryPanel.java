package com.edaizpechi.ui.panels;

import com.edaizpechi.model.*;
import com.edaizpechi.service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Панель управления доставкой
 */
public class DeliveryPanel extends JPanel {
    private final DeliveryService deliveryService;
    private final OrderService orderService;
    
    private JTable deliveriesTable;
    private DefaultTableModel deliveriesTableModel;
    
    public DeliveryPanel(DeliveryService deliveryService, OrderService orderService) {
        this.deliveryService = deliveryService;
        this.orderService = orderService;
        
        initializeComponents();
        setupLayout();
        refreshData();
    }
    
    private void initializeComponents() {
        // Таблица доставок
        String[] columns = {"ID", "Заказ №", "Курьер ID", "Статус", "Начало", "Конец"};
        deliveriesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        deliveriesTable = new JTable(deliveriesTableModel);
        deliveriesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("🚚 Управление доставкой");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        
        JScrollPane scrollPane = new JScrollPane(deliveriesTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Доставки"));
        
        add(titleLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    public void refreshData() {
        deliveriesTableModel.setRowCount(0);
        
        for (Delivery delivery : deliveryService.getAllDeliveries()) {
            Object[] row = {
                delivery.getDeliveryId(),
                delivery.getOrderId(),
                delivery.getCourierId(),
                delivery.getDeliveryStatus(),
                delivery.getDeliveryStart() != null ? 
                    delivery.getDeliveryStart().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) : "-",
                delivery.getDeliveryEnd() != null ? 
                    delivery.getDeliveryEnd().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) : "-"
            };
            deliveriesTableModel.addRow(row);
        }
    }
}
