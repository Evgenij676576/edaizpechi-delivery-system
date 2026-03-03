package com.edaizpechi.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Модель доставки
 */
public class Delivery implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum DeliveryStatus {
        ОЖИДАЕТ("ожидает"),
        В_ПУТИ("в пути"),
        ДОСТАВЛЕНО("доставлено"),
        ОТМЕНА("отмена");
        
        private final String displayName;
        
        DeliveryStatus(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private int deliveryId;
    private int orderId;
    private int courierId;
    private LocalDateTime deliveryStart;
    private LocalDateTime deliveryEnd;
    private DeliveryStatus deliveryStatus;
    
    public Delivery() {}
    
    public Delivery(int deliveryId, int orderId, int courierId) {
        this.deliveryId = deliveryId;
        this.orderId = orderId;
        this.courierId = courierId;
        this.deliveryStatus = DeliveryStatus.ОЖИДАЕТ;
    }
    
    // Getters and Setters
    public int getDeliveryId() { return deliveryId; }
    public void setDeliveryId(int deliveryId) { this.deliveryId = deliveryId; }
    
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    
    public int getCourierId() { return courierId; }
    public void setCourierId(int courierId) { this.courierId = courierId; }
    
    public LocalDateTime getDeliveryStart() { return deliveryStart; }
    public void setDeliveryStart(LocalDateTime deliveryStart) { this.deliveryStart = deliveryStart; }
    
    public LocalDateTime getDeliveryEnd() { return deliveryEnd; }
    public void setDeliveryEnd(LocalDateTime deliveryEnd) { this.deliveryEnd = deliveryEnd; }
    
    public DeliveryStatus getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(DeliveryStatus deliveryStatus) { this.deliveryStatus = deliveryStatus; }
    
    @Override
    public String toString() {
        return String.format("Доставка №%d: Заказ №%d, Курьер №%d - %s", 
                           deliveryId, orderId, courierId, deliveryStatus);
    }
}
