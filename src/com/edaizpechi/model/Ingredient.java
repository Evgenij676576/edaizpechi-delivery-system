package com.edaizpechi.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Модель ингредиента/сырья
 */
public class Ingredient implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int ingredientId;
    private String name;
    private String unit; // единица измерения (кг, л, шт)
    private BigDecimal quantity; // текущее количество на складе
    private BigDecimal minQuantity; // минимальный остаток
    private BigDecimal price; // цена за единицу
    private LocalDate expiryDate; // срок годности
    private String supplier; // поставщик
    
    public Ingredient() {}
    
    public Ingredient(int ingredientId, String name, String unit, BigDecimal quantity, 
                     BigDecimal minQuantity, BigDecimal price) {
        this.ingredientId = ingredientId;
        this.name = name;
        this.unit = unit;
        this.quantity = quantity;
        this.minQuantity = minQuantity;
        this.price = price;
    }
    
    // Getters and Setters
    public int getIngredientId() { return ingredientId; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    
    public BigDecimal getMinQuantity() { return minQuantity; }
    public void setMinQuantity(BigDecimal minQuantity) { this.minQuantity = minQuantity; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    
    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }
    
    public boolean isLowStock() {
        return quantity.compareTo(minQuantity) <= 0;
    }
    
    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }
    
    public boolean isExpiringSoon() {
        return expiryDate != null && 
               expiryDate.isBefore(LocalDate.now().plusDays(7)) &&
               !isExpired();
    }
    
    @Override
    public String toString() {
        return String.format("%s: %.2f %s (мин: %.2f %s) - %.2f руб/%s", 
                           name, quantity, unit, minQuantity, unit, price, unit);
    }
}
