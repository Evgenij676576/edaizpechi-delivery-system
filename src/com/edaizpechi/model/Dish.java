package com.edaizpechi.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Модель блюда в меню
 */
public class Dish implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int dishId;
    private String dishName;
    private String category;
    private BigDecimal price;
    private String description;
    private boolean available;
    
    public Dish() {}
    
    public Dish(int dishId, String dishName, String category, BigDecimal price, String description) {
        this.dishId = dishId;
        this.dishName = dishName;
        this.category = category;
        this.price = price;
        this.description = description;
        this.available = true;
    }
    
    // Getters and Setters
    public int getDishId() { return dishId; }
    public void setDishId(int dishId) { this.dishId = dishId; }
    
    public String getDishName() { return dishName; }
    public void setDishName(String dishName) { this.dishName = dishName; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    
    @Override
    public String toString() {
        return String.format("%s - %s руб. (%s) %s", 
                           dishName, price, category, available ? "" : "[НЕ ДОСТУПНО]");
    }
}