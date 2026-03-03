package com.edaizpechi.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Модель избранного блюда клиента
 */
public class Favorite implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int favoriteId;
    private int clientId;
    private int dishId;
    private LocalDate addedDate;
    
    public Favorite() {
        this.addedDate = LocalDate.now();
    }
    
    public Favorite(int favoriteId, int clientId, int dishId) {
        this.favoriteId = favoriteId;
        this.clientId = clientId;
        this.dishId = dishId;
        this.addedDate = LocalDate.now();
    }
    
    // Getters and Setters
    public int getFavoriteId() { return favoriteId; }
    public void setFavoriteId(int favoriteId) { this.favoriteId = favoriteId; }
    
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    
    public int getDishId() { return dishId; }
    public void setDishId(int dishId) { this.dishId = dishId; }
    
    public LocalDate getAddedDate() { return addedDate; }
    public void setAddedDate(LocalDate addedDate) { this.addedDate = addedDate; }
    
    @Override
    public String toString() {
        return String.format("Избранное №%d: Клиент №%d, Блюдо №%d", 
                           favoriteId, clientId, dishId);
    }
}
