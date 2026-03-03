package com.edaizpechi.service;

import com.edaizpechi.model.Ingredient;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис управления складом и ингредиентами
 */
public class InventoryService {
    private Map<Integer, Ingredient> ingredients;
    private int nextIngredientId;
    
    public InventoryService() {
        this.ingredients = new HashMap<>();
        this.nextIngredientId = 1;
        initializeDefaultIngredients();
    }
    
    /**
     * Инициализация базовых ингредиентов
     */
    private void initializeDefaultIngredients() {
        // Основные ингредиенты для пиццы
        addIngredient("Мука пшеничная", "кг", new BigDecimal("50"), new BigDecimal("10"), new BigDecimal("45"));
        addIngredient("Сыр моцарелла", "кг", new BigDecimal("20"), new BigDecimal("5"), new BigDecimal("450"));
        addIngredient("Томатный соус", "л", new BigDecimal("15"), new BigDecimal("3"), new BigDecimal("120"));
        addIngredient("Пепперони", "кг", new BigDecimal("10"), new BigDecimal("2"), new BigDecimal("380"));
        
        // Для пирогов
        addIngredient("Капуста", "кг", new BigDecimal("25"), new BigDecimal("5"), new BigDecimal("35"));
        addIngredient("Мясо говядина", "кг", new BigDecimal("15"), new BigDecimal("3"), new BigDecimal("520"));
        addIngredient("Картофель", "кг", new BigDecimal("30"), new BigDecimal("10"), new BigDecimal("28"));
        
        // Напитки
        addIngredient("Кока-кола 0.5л", "шт", new BigDecimal("100"), new BigDecimal("20"), new BigDecimal("45"));
        addIngredient("Сок апельсиновый", "л", new BigDecimal("50"), new BigDecimal("10"), new BigDecimal("85"));
        
        // Для салатов
        addIngredient("Салат листовой", "кг", new BigDecimal("8"), new BigDecimal("2"), new BigDecimal("180"));
        addIngredient("Помидоры", "кг", new BigDecimal("20"), new BigDecimal("5"), new BigDecimal("95"));
        addIngredient("Огурцы", "кг", new BigDecimal("15"), new BigDecimal("3"), new BigDecimal("85"));
    }
    
    public int addIngredient(String name, String unit, BigDecimal quantity, 
                            BigDecimal minQuantity, BigDecimal price) {
        Ingredient ingredient = new Ingredient(nextIngredientId++, name, unit, quantity, minQuantity, price);
        ingredients.put(ingredient.getIngredientId(), ingredient);
        return ingredient.getIngredientId();
    }
    
    public int addIngredient(String name, String unit, BigDecimal quantity, 
                            BigDecimal minQuantity, BigDecimal price, String supplier) {
        Ingredient ingredient = new Ingredient(nextIngredientId++, name, unit, quantity, minQuantity, price);
        ingredient.setSupplier(supplier);
        ingredients.put(ingredient.getIngredientId(), ingredient);
        return ingredient.getIngredientId();
    }
    
    public void restockIngredient(int ingredientId, BigDecimal amount) {
        Ingredient ingredient = ingredients.get(ingredientId);
        if (ingredient != null) {
            BigDecimal newQuantity = ingredient.getQuantity().add(amount);
            ingredient.setQuantity(newQuantity);
        }
    }
    
    public void deleteIngredient(int ingredientId) {
        ingredients.remove(ingredientId);
    }
    
    public Ingredient getIngredientById(int ingredientId) {
        return ingredients.get(ingredientId);
    }
    
    public List<Ingredient> getAllIngredients() {
        return new ArrayList<>(ingredients.values());
    }
    
    /**
     * Получить ингредиенты с низким остатком
     */
    public List<Ingredient> getLowStockIngredients() {
        return ingredients.values().stream()
                .filter(Ingredient::isLowStock)
                .collect(Collectors.toList());
    }
    
    /**
     * Получить просроченные ингредиенты
     */
    public List<Ingredient> getExpiredIngredients() {
        return ingredients.values().stream()
                .filter(Ingredient::isExpired)
                .collect(Collectors.toList());
    }
    
    /**
     * Получить ингредиенты с истекающим сроком годности
     */
    public List<Ingredient> getExpiringSoonIngredients() {
        return ingredients.values().stream()
                .filter(Ingredient::isExpiringSoon)
                .collect(Collectors.toList());
    }
    
    /**
     * Списание ингредиента
     */
    public boolean consumeIngredient(int ingredientId, BigDecimal quantity) {
        Ingredient ingredient = ingredients.get(ingredientId);
        if (ingredient == null) return false;
        
        BigDecimal newQuantity = ingredient.getQuantity().subtract(quantity);
        if (newQuantity.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Недостаточно ингредиента: " + ingredient.getName());
            return false;
        }
        
        ingredient.setQuantity(newQuantity);
        
        if (ingredient.isLowStock()) {
            System.out.println("ВНИМАНИЕ: Низкий остаток " + ingredient.getName());
        }
        
        return true;
    }
    
    /**
     * Поступление ингредиента
     */
    public void receiveIngredient(int ingredientId, BigDecimal quantity, LocalDate expiryDate) {
        Ingredient ingredient = ingredients.get(ingredientId);
        if (ingredient != null) {
            BigDecimal newQuantity = ingredient.getQuantity().add(quantity);
            ingredient.setQuantity(newQuantity);
            if (expiryDate != null) {
                ingredient.setExpiryDate(expiryDate);
            }
            System.out.printf("Поступление: %s - %.2f %s\n", 
                            ingredient.getName(), quantity, ingredient.getUnit());
        }
    }
    
    /**
     * Формирование заявки на закупку
     */
    public List<Ingredient> generatePurchaseOrder() {
        return getLowStockIngredients();
    }
    
    /**
     * Расчет стоимости ингредиентов на складе
     */
    public BigDecimal calculateInventoryValue() {
        return ingredients.values().stream()
                .map(ing -> ing.getQuantity().multiply(ing.getPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * Поиск ингредиентов
     */
    public List<Ingredient> searchIngredients(String query) {
        String lowerQuery = query.toLowerCase();
        return ingredients.values().stream()
                .filter(ing -> ing.getName().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }
    
    public void displayInventoryStatus() {
        System.out.println("\n=== СОСТОЯНИЕ СКЛАДА ===");
        System.out.printf("Общая стоимость: %.2f руб.\n", calculateInventoryValue());
        
        List<Ingredient> lowStock = getLowStockIngredients();
        if (!lowStock.isEmpty()) {
            System.out.println("\nНИЗКИЙ ОСТАТОК:");
            for (Ingredient ing : lowStock) {
                System.out.println("  " + ing);
            }
        }
        
        List<Ingredient> expiring = getExpiringSoonIngredients();
        if (!expiring.isEmpty()) {
            System.out.println("\nИСТЕКАЕТ СРОК ГОДНОСТИ:");
            for (Ingredient ing : expiring) {
                System.out.printf("  %s - до %s\n", ing.getName(), ing.getExpiryDate());
            }
        }
        
        List<Ingredient> expired = getExpiredIngredients();
        if (!expired.isEmpty()) {
            System.out.println("\nПРОСРОЧЕННЫЕ:");
            for (Ingredient ing : expired) {
                System.out.printf("  %s - просрочен с %s\n", ing.getName(), ing.getExpiryDate());
            }
        }
        
        System.out.println("========================\n");
    }
}
