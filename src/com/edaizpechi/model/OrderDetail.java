package com.edaizpechi.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Модель детали заказа (состав заказа)
 */
public class OrderDetail implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int orderDetailId;
    private int orderId;
    private int dishId;
    private int quantity;
    private BigDecimal priceAtOrder;
    private String dishName; // для удобства отображения
    
    public OrderDetail() {}
    
    public OrderDetail(int orderDetailId, int orderId, int dishId, int quantity, BigDecimal priceAtOrder) {
        this.orderDetailId = orderDetailId;
        this.orderId = orderId;
        this.dishId = dishId;
        this.quantity = quantity;
        this.priceAtOrder = priceAtOrder;
    }
    
    public OrderDetail(int dishId, String dishName, int quantity, BigDecimal priceAtOrder) {
        this.dishId = dishId;
        this.dishName = dishName;
        this.quantity = quantity;
        this.priceAtOrder = priceAtOrder;
    }
    
    // Getters and Setters
    public int getOrderDetailId() { return orderDetailId; }
    public void setOrderDetailId(int orderDetailId) { this.orderDetailId = orderDetailId; }
    
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    
    public int getDishId() { return dishId; }
    public void setDishId(int dishId) { this.dishId = dishId; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public BigDecimal getPriceAtOrder() { return priceAtOrder; }
    public void setPriceAtOrder(BigDecimal priceAtOrder) { this.priceAtOrder = priceAtOrder; }
    
    public String getDishName() { return dishName; }
    public void setDishName(String dishName) { this.dishName = dishName; }
    
    public BigDecimal getSubtotal() {
        return priceAtOrder.multiply(BigDecimal.valueOf(quantity));
    }
    
    @Override
    public String toString() {
        return String.format("%s x%d = %s руб.", 
                           dishName != null ? dishName : "Блюдо #" + dishId, 
                           quantity, getSubtotal());
    }
}