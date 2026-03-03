package com.edaizpechi.service;

import com.edaizpechi.model.Dish;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис управления меню
 */
public class MenuService {
    private Map<Integer, Dish> dishes;
    private int nextDishId;
    
    public MenuService() {
        this.dishes = new HashMap<>();
        this.nextDishId = 1;
        initializeDefaultMenu();
    }
    
    /**
     * Инициализация меню по умолчанию
     */
    private void initializeDefaultMenu() {
        // Меню пустое - добавьте блюда через интерфейс
    }
    
    public void addDish(String name, String category, BigDecimal price, String description) {
        Dish dish = new Dish(nextDishId++, name, category, price, description);
        dishes.put(dish.getDishId(), dish);
    }
    
    public List<Dish> getAllDishes() {
        return new ArrayList<>(dishes.values());
    }
    
    public List<Dish> getAvailableDishes() {
        return dishes.values().stream()
                .filter(Dish::isAvailable)
                .collect(Collectors.toList());
    }
    
    public List<Dish> getDishesByCategory(String category) {
        return dishes.values().stream()
                .filter(dish -> dish.getCategory().equalsIgnoreCase(category))
                .filter(Dish::isAvailable)
                .collect(Collectors.toList());
    }
    
    public Set<String> getCategories() {
        return dishes.values().stream()
                .map(Dish::getCategory)
                .collect(Collectors.toSet());
    }
    
    public Dish getDishById(int dishId) {
        return dishes.get(dishId);
    }
    
    public List<Dish> searchDishes(String query) {
        String lowerQuery = query.toLowerCase();
        return dishes.values().stream()
                .filter(dish -> dish.getDishName().toLowerCase().contains(lowerQuery) ||
                               dish.getDescription().toLowerCase().contains(lowerQuery))
                .filter(Dish::isAvailable)
                .collect(Collectors.toList());
    }
    
    public void setDishAvailability(int dishId, boolean available) {
        Dish dish = dishes.get(dishId);
        if (dish != null) {
            dish.setAvailable(available);
        }
    }
    
    public void updateDishPrice(int dishId, BigDecimal newPrice) {
        Dish dish = dishes.get(dishId);
        if (dish != null) {
            dish.setPrice(newPrice);
        }
    }
    
    /**
     * Загрузить блюда из списка
     */
    public void loadDishes(List<Dish> loadedDishes) {
        dishes.clear();
        nextDishId = 1;
        
        for (Dish dish : loadedDishes) {
            dishes.put(dish.getDishId(), dish);
            if (dish.getDishId() >= nextDishId) {
                nextDishId = dish.getDishId() + 1;
            }
        }
    }
    
    public void displayMenu() {
        System.out.println("\n=== МЕНЮ ===");
        Map<String, List<Dish>> dishesByCategory = getAvailableDishes().stream()
                .collect(Collectors.groupingBy(Dish::getCategory));
        
        for (Map.Entry<String, List<Dish>> entry : dishesByCategory.entrySet()) {
            System.out.println("\n" + entry.getKey().toUpperCase() + ":");
            for (Dish dish : entry.getValue()) {
                System.out.printf("  %d. %s\n", dish.getDishId(), dish);
            }
        }
        System.out.println();
    }
}