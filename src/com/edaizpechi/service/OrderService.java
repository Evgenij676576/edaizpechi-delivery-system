package com.edaizpechi.service;

import com.edaizpechi.model.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис управления заказами
 */
public class OrderService {
    private Map<Integer, Order> orders;
    private Map<Integer, Client> clients;
    private int nextOrderId;
    private int nextClientId;
    private MenuService menuService;
    
    public OrderService() {
        this.orders = new HashMap<>();
        this.clients = new HashMap<>();
        this.nextOrderId = 1001; // Начинаем с 1001 для красоты
        this.nextClientId = 1;
        initializeTestClients();
    }
    
    public void setMenuService(MenuService menuService) {
        this.menuService = menuService;
    }
    
    /**
     * Инициализация тестовых клиентов
     */
    private void initializeTestClients() {
        addClient("Иванов", "Иван", "+7-900-123-45-67", "г. Заречный, ул. Ленина, 15, кв. 23", "ivan@mail.ru");
        addClient("Петрова", "Мария", "+7-900-234-56-78", "г. Белоярский, ул. Мира, 8, кв. 45", "maria@mail.ru");
        addClient("Сидоров", "Петр", "+7-900-345-67-89", "г. Заречный, ул. Гагарина, 22, кв. 12", "petr@mail.ru");
    }
    
    public int addClient(String family, String name, String phone, String address, String email) {
        Client client = new Client(nextClientId++, family, name, phone, address, email);
        clients.put(client.getClientId(), client);
        return client.getClientId();
    }
    
    public Client getClientById(int clientId) {
        return clients.get(clientId);
    }
    
    public Client findClientByPhone(String phone) {
        return clients.values().stream()
                .filter(client -> client.getPhone().equals(phone))
                .findFirst()
                .orElse(null);
    }
    
    public List<Client> getAllClients() {
        return new ArrayList<>(clients.values());
    }
    
    /**
     * Создание нового заказа
     */
    public Order createOrder(int clientId, String deliveryAddress, Order.PaymentMethod paymentMethod) {
        Order order = new Order(nextOrderId++, clientId, deliveryAddress, paymentMethod);
        orders.put(order.getOrderId(), order);
        return order;
    }
    
    /**
     * Добавление блюда в заказ
     */
    public boolean addDishToOrder(int orderId, int dishId, int quantity) {
        Order order = orders.get(orderId);
        if (order == null) return false;
        
        if (menuService != null) {
            Dish dish = menuService.getDishById(dishId);
            if (dish == null || !dish.isAvailable()) return false;
            
            OrderDetail detail = new OrderDetail(dishId, dish.getDishName(), quantity, dish.getPrice());
            order.addOrderDetail(detail);
            return true;
        }
        return false;
    }
    
    public Order getOrderById(int orderId) {
        return orders.get(orderId);
    }
    
    public List<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }
    
    public List<Order> getOrdersByClient(int clientId) {
        return orders.values().stream()
                .filter(order -> order.getClientId() == clientId)
                .collect(Collectors.toList());
    }
    
    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orders.values().stream()
                .filter(order -> order.getStatus() == status)
                .collect(Collectors.toList());
    }
    
    public List<Order> getTodayOrders() {
        return orders.values().stream()
                .filter(order -> order.getOrderDate().toLocalDate().equals(LocalDateTime.now().toLocalDate()))
                .collect(Collectors.toList());
    }
    
    /**
     * Обновление статуса заказа
     */
    public boolean updateOrderStatus(int orderId, Order.OrderStatus newStatus) {
        Order order = orders.get(orderId);
        if (order != null) {
            order.setStatus(newStatus);
            System.out.printf("Заказ №%d: статус изменен на '%s'\n", orderId, newStatus);
            return true;
        }
        return false;
    }
    
    /**
     * Отмена заказа
     */
    public boolean cancelOrder(int orderId) {
        return updateOrderStatus(orderId, Order.OrderStatus.ОТМЕНЕН);
    }
    
    /**
     * Подтверждение заказа (переход в готовку)
     */
    public boolean confirmOrder(int orderId) {
        return updateOrderStatus(orderId, Order.OrderStatus.ГОТОВИТСЯ);
    }
    
    /**
     * Отправка заказа в доставку
     */
    public boolean sendToDelivery(int orderId) {
        return updateOrderStatus(orderId, Order.OrderStatus.В_ДОСТАВКЕ);
    }
    
    /**
     * Завершение заказа
     */
    public boolean completeOrder(int orderId) {
        return updateOrderStatus(orderId, Order.OrderStatus.ВЫПОЛНЕН);
    }
    
    /**
     * Расчет общей суммы продаж за период
     */
    public BigDecimal calculateTotalSales() {
        return orders.values().stream()
                .filter(order -> order.getStatus() == Order.OrderStatus.ВЫПОЛНЕН)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * Расчет суммы продаж за сегодня
     */
    public BigDecimal calculateTodaySales() {
        return getTodayOrders().stream()
                .filter(order -> order.getStatus() == Order.OrderStatus.ВЫПОЛНЕН)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public void displayOrderDetails(int orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            System.out.println("Заказ не найден!");
            return;
        }
        
        Client client = clients.get(order.getClientId());
        
        System.out.println("\n=== ДЕТАЛИ ЗАКАЗА ===");
        System.out.printf("Заказ №%d от %s\n", order.getOrderId(), order.getOrderDate());
        System.out.printf("Клиент: %s\n", client != null ? client.getFullName() : "Неизвестен");
        System.out.printf("Телефон: %s\n", client != null ? client.getPhone() : "Неизвестен");
        System.out.printf("Адрес доставки: %s\n", order.getDeliveryAddress());
        System.out.printf("Способ оплаты: %s\n", order.getPaymentMethod());
        System.out.printf("Статус: %s\n", order.getStatus());
        
        System.out.println("\nСостав заказа:");
        for (OrderDetail detail : order.getOrderDetails()) {
            System.out.printf("  %s\n", detail);
        }
        
        System.out.printf("\nИтого: %s руб.\n", order.getTotalAmount());
        System.out.println("====================\n");
    }
}