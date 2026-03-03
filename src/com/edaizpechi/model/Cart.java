package com.edaizpechi.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Модель корзины покупок
 */
public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int cartId;
    private int clientId;
    private int dishId;
    private int quantity;
    private LocalDateTime addedAt;
    
    public Cart() {
        this.addedAt = LocalDateTime.now();
        this.quantity = 1;
    }
    
    public Cart(int cartId, int clientId, int dishId, int quantity) {
        this.cartId = cartId;
        this.clientId = clientId;
        this.dishId = dishId;
        this.quantity = quantity;
        this.addedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public int getCartId() { return cartId; }
    public void setCartId(int cartId) { this.cartId = cartId; }
    
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    
    public int getDishId() { return dishId; }
    public void setDishId(int dishId) { this.dishId = dishId; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public LocalDateTime getAddedAt() { return addedAt; }
    public void setAddedAt(LocalDateTime addedAt) { this.addedAt = addedAt; }
    
    @Override
    public String toString() {
        return String.format("Корзина №%d: Клиент №%d, Блюдо №%d x%d", 
                           cartId, clientId, dishId, quantity);
    }
}
