package com.edaizpechi.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Модель приготовления заказа
 */
public class Cooking implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum CookStatus {
        ОЖИДАЕТ("ожидает"),
        ГОТОВИТСЯ("готовится"),
        ГОТОВО("готово"),
        ОТМЕНЕНО("отменено");
        
        private final String displayName;
        
        CookStatus(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private int cookingId;
    private int orderId;
    private int restaurantId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private CookStatus cookStatus;
    
    public Cooking() {
        this.cookStatus = CookStatus.ОЖИДАЕТ;
    }
    
    public Cooking(int cookingId, int orderId, int restaurantId) {
        this.cookingId = cookingId;
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.cookStatus = CookStatus.ОЖИДАЕТ;
    }
    
    // Getters and Setters
    public int getCookingId() { return cookingId; }
    public void setCookingId(int cookingId) { this.cookingId = cookingId; }
    
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    
    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }
    
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    
    public CookStatus getCookStatus() { return cookStatus; }
    public void setCookStatus(CookStatus cookStatus) { this.cookStatus = cookStatus; }
    
    @Override
    public String toString() {
        return String.format("Приготовление №%d: Заказ №%d в ресторане №%d - %s", 
                           cookingId, orderId, restaurantId, cookStatus);
    }
}
