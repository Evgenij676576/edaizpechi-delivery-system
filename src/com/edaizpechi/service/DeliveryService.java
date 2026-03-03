package com.edaizpechi.service;

import com.edaizpechi.model.Delivery;
import com.edaizpechi.model.Employee;
import java.util.*;

/**
 * Сервис управления доставкой
 */
public class DeliveryService {
    private Map<Integer, Delivery> deliveries;
    private int nextDeliveryId;
    
    public DeliveryService() {
        this.deliveries = new HashMap<>();
        this.nextDeliveryId = 1;
    }
    
    /**
     * Создание доставки
     */
    public Delivery createDelivery(int orderId, int courierId) {
        Delivery delivery = new Delivery(nextDeliveryId++, orderId, courierId);
        delivery.setDeliveryStart(java.time.LocalDateTime.now());
        deliveries.put(delivery.getDeliveryId(), delivery);
        return delivery;
    }
    
    /**
     * Получение всех доставок
     */
    public List<Delivery> getAllDeliveries() {
        return new ArrayList<>(deliveries.values());
    }
    
    /**
     * Получение доставки по ID
     */
    public Delivery getDeliveryById(int deliveryId) {
        return deliveries.get(deliveryId);
    }
    
    /**
     * Получение доставки по ID заказа
     */
    public Delivery getDeliveryByOrderId(int orderId) {
        return deliveries.values().stream()
                .filter(d -> d.getOrderId() == orderId)
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Обновление статуса доставки
     */
    public boolean updateDeliveryStatus(int deliveryId, Delivery.DeliveryStatus newStatus) {
        Delivery delivery = deliveries.get(deliveryId);
        if (delivery != null) {
            delivery.setDeliveryStatus(newStatus);
            if (newStatus == Delivery.DeliveryStatus.ДОСТАВЛЕНО) {
                delivery.setDeliveryEnd(java.time.LocalDateTime.now());
            }
            return true;
        }
        return false;
    }
    
    /**
     * Получение доставок курьера
     */
    public List<Delivery> getDeliveriesByCourier(int courierId) {
        List<Delivery> courierDeliveries = new ArrayList<>();
        for (Delivery delivery : deliveries.values()) {
            if (delivery.getCourierId() == courierId) {
                courierDeliveries.add(delivery);
            }
        }
        return courierDeliveries;
    }
    
    /**
     * Получение активных доставок курьера
     */
    public List<Delivery> getActiveDeliveriesByCourier(int courierId) {
        List<Delivery> activeDeliveries = new ArrayList<>();
        for (Delivery delivery : deliveries.values()) {
            if (delivery.getCourierId() == courierId && 
                delivery.getDeliveryStatus() == Delivery.DeliveryStatus.В_ПУТИ) {
                activeDeliveries.add(delivery);
            }
        }
        return activeDeliveries;
    }
    
    /**
     * Получение доступных курьеров (из EmployeeService)
     */
    public List<Employee> getAvailableCouriers() {
        // Этот метод будет использовать EmployeeService
        return new ArrayList<>();
    }
}
