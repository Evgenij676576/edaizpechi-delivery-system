package com.edaizpechi.ui.panels;

import com.edaizpechi.model.Employee;
import com.edaizpechi.service.OrderService;
import com.edaizpechi.service.MenuService;
import com.edaizpechi.service.DeliveryService;
import com.edaizpechi.ui.components.StyledPanel;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

/**
 * Панель дашборда с общей статистикой
 */
public class DashboardPanel extends JPanel {
    private final OrderService orderService;
    private final MenuService menuService;
    private final DeliveryService deliveryService;
    private final Employee currentUser;
    
    private JLabel totalOrdersLabel;
    private JLabel todayOrdersLabel;
    private JLabel totalRevenueLabel;
    private JLabel todayRevenueLabel;
    private JLabel activeCouriersLabel;
    private JLabel availableDishesLabel;
    
    public DashboardPanel(OrderService orderService, MenuService menuService, 
                         DeliveryService deliveryService, Employee currentUser) {
        this.orderService = orderService;
        this.menuService = menuService;
        this.deliveryService = deliveryService;
        this.currentUser = currentUser;
        
        initializeComponents();
        setupLayout();
        refreshData();
    }
    
    private void initializeComponents() {
        totalOrdersLabel = new JLabel("0");
        todayOrdersLabel = new JLabel("0");
        totalRevenueLabel = new JLabel("0 ₽");
        todayRevenueLabel = new JLabel("0 ₽");
        activeCouriersLabel = new JLabel("0");
        availableDishesLabel = new JLabel("0");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Заголовок
        String titleText = "📊 Панель управления";
        if (currentUser.getRole() == Employee.EmployeeRole.КУРЬЕР) {
            titleText = "📊 Моя статистика - " + currentUser.getFullName();
        }
        JLabel titleLabel = new JLabel(titleText);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        titleLabel.setForeground(new Color(52, 73, 94));
        
        // Сетка со статистикой
        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 15, 15));
        statsGrid.setOpaque(false);
        
        // Для курьера показываем персональную статистику
        if (currentUser.getRole() == Employee.EmployeeRole.КУРЬЕР) {
            statsGrid.add(createStatCard("📦 Доставлено заказов", totalOrdersLabel, new Color(52, 152, 219)));
            statsGrid.add(createStatCard("📅 Доставлено сегодня", todayOrdersLabel, new Color(46, 204, 113)));
            statsGrid.add(createStatCard("💰 Заработано всего", totalRevenueLabel, new Color(155, 89, 182)));
            statsGrid.add(createStatCard("💵 Заработано сегодня", todayRevenueLabel, new Color(230, 126, 34)));
            statsGrid.add(createStatCard("⭐ Рейтинг", activeCouriersLabel, new Color(241, 196, 15)));
            statsGrid.add(createStatCard("🚚 Активных доставок", availableDishesLabel, new Color(231, 76, 60)));
        } else {
            // Общая статистика для остальных ролей
            statsGrid.add(createStatCard("📦 Всего заказов", totalOrdersLabel, new Color(52, 152, 219)));
            statsGrid.add(createStatCard("📅 Заказов сегодня", todayOrdersLabel, new Color(46, 204, 113)));
            statsGrid.add(createStatCard("💰 Общая выручка", totalRevenueLabel, new Color(155, 89, 182)));
            statsGrid.add(createStatCard("💵 Выручка сегодня", todayRevenueLabel, new Color(230, 126, 34)));
            statsGrid.add(createStatCard("🚚 Активных курьеров", activeCouriersLabel, new Color(231, 76, 60)));
            statsGrid.add(createStatCard("🍕 Доступных блюд", availableDishesLabel, new Color(26, 188, 156)));
        }
        
        add(titleLabel, BorderLayout.NORTH);
        add(statsGrid, BorderLayout.CENTER);
    }
    
    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        StyledPanel card = new StyledPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        titleLbl.setForeground(new Color(127, 140, 141));
        
        valueLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
        valueLabel.setForeground(accentColor);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    public void refreshData() {
        if (currentUser.getRole() == Employee.EmployeeRole.КУРЬЕР) {
            // Статистика для курьера
            int courierId = currentUser.getEmployeeId();
            
            // Считаем доставленные заказы курьера
            long deliveredCount = deliveryService.getAllDeliveries().stream()
                .filter(d -> d.getCourierId() == courierId)
                .filter(d -> d.getDeliveryStatus() == com.edaizpechi.model.Delivery.DeliveryStatus.ДОСТАВЛЕНО)
                .count();
            totalOrdersLabel.setText(String.valueOf(deliveredCount));
            
            // Доставлено сегодня
            long deliveredToday = deliveryService.getAllDeliveries().stream()
                .filter(d -> d.getCourierId() == courierId)
                .filter(d -> d.getDeliveryStatus() == com.edaizpechi.model.Delivery.DeliveryStatus.ДОСТАВЛЕНО)
                .filter(d -> d.getDeliveryEnd() != null && 
                           d.getDeliveryEnd().toLocalDate().equals(java.time.LocalDate.now()))
                .count();
            todayOrdersLabel.setText(String.valueOf(deliveredToday));
            
            // Заработано (примерно 10% от суммы заказа)
            BigDecimal totalEarned = deliveryService.getAllDeliveries().stream()
                .filter(d -> d.getCourierId() == courierId)
                .filter(d -> d.getDeliveryStatus() == com.edaizpechi.model.Delivery.DeliveryStatus.ДОСТАВЛЕНО)
                .map(d -> {
                    com.edaizpechi.model.Order order = orderService.getOrderById(d.getOrderId());
                    return order != null ? order.getTotalAmount().multiply(new BigDecimal("0.10")) : BigDecimal.ZERO;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            totalRevenueLabel.setText(totalEarned.intValue() + " ₽");
            
            // Заработано сегодня
            BigDecimal earnedToday = deliveryService.getAllDeliveries().stream()
                .filter(d -> d.getCourierId() == courierId)
                .filter(d -> d.getDeliveryStatus() == com.edaizpechi.model.Delivery.DeliveryStatus.ДОСТАВЛЕНО)
                .filter(d -> d.getDeliveryEnd() != null && 
                           d.getDeliveryEnd().toLocalDate().equals(java.time.LocalDate.now()))
                .map(d -> {
                    com.edaizpechi.model.Order order = orderService.getOrderById(d.getOrderId());
                    return order != null ? order.getTotalAmount().multiply(new BigDecimal("0.10")) : BigDecimal.ZERO;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            todayRevenueLabel.setText(earnedToday.intValue() + " ₽");
            
            // Рейтинг (5.0 по умолчанию)
            activeCouriersLabel.setText("5.0");
            
            // Активные доставки
            long activeDeliveries = deliveryService.getAllDeliveries().stream()
                .filter(d -> d.getCourierId() == courierId)
                .filter(d -> d.getDeliveryStatus() == com.edaizpechi.model.Delivery.DeliveryStatus.В_ПУТИ)
                .count();
            availableDishesLabel.setText(String.valueOf(activeDeliveries));
            
        } else {
            // Общая статистика для остальных ролей
            totalOrdersLabel.setText(String.valueOf(orderService.getAllOrders().size()));
            todayOrdersLabel.setText(String.valueOf(orderService.getTodayOrders().size()));
            
            BigDecimal totalRevenue = orderService.getAllOrders().stream()
                .map(o -> o.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            totalRevenueLabel.setText(totalRevenue + " ₽");
            
            BigDecimal todayRevenue = orderService.getTodayOrders().stream()
                .map(o -> o.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            todayRevenueLabel.setText(todayRevenue + " ₽");
            
            activeCouriersLabel.setText(String.valueOf(deliveryService.getAvailableCouriers().size()));
            availableDishesLabel.setText(String.valueOf(menuService.getAvailableDishes().size()));
        }
    }
}
