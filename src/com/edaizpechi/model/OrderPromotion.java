package com.edaizpechi.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Модель связи заказа с промокодом (применённая скидка)
 */
public class OrderPromotion implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int orderPromoId;
    private int orderId;
    private int promoId;
    private BigDecimal discountApplied;
    
    public OrderPromotion() {
        this.discountApplied = BigDecimal.ZERO;
    }
    
    public OrderPromotion(int orderPromoId, int orderId, int promoId, BigDecimal discountApplied) {
        this.orderPromoId = orderPromoId;
        this.orderId = orderId;
        this.promoId = promoId;
        this.discountApplied = discountApplied;
    }
    
    // Getters and Setters
    public int getOrderPromoId() { return orderPromoId; }
    public void setOrderPromoId(int orderPromoId) { this.orderPromoId = orderPromoId; }
    
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    
    public int getPromoId() { return promoId; }
    public void setPromoId(int promoId) { this.promoId = promoId; }
    
    public BigDecimal getDiscountApplied() { return discountApplied; }
    public void setDiscountApplied(BigDecimal discountApplied) { this.discountApplied = discountApplied; }
    
    @Override
    public String toString() {
        return String.format("Промокод в заказе №%d: скидка %s руб.", 
                           orderId, discountApplied);
    }
}
