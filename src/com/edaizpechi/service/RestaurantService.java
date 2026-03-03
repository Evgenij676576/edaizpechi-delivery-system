package com.edaizpechi.service;

import com.edaizpechi.model.Restaurant;
import java.util.*;

/**
 * Сервис управления ресторанами
 */
public class RestaurantService {
    private Map<Integer, Restaurant> restaurants;
    private int nextRestaurantId;
    
    public RestaurantService() {
        this.restaurants = new HashMap<>();
        this.nextRestaurantId = 1;
        initializeDefaultRestaurants();
    }
    
    /**
     * Инициализация ресторанов по умолчанию
     */
    private void initializeDefaultRestaurants() {
        // Рестораны не добавлены - добавьте через интерфейс
    }
    
    public int addRestaurant(String name, String address, String city, String phone) {
        Restaurant restaurant = new Restaurant(nextRestaurantId++, name, address, city, phone);
        restaurants.put(restaurant.getRestaurantId(), restaurant);
        return restaurant.getRestaurantId();
    }
    
    public Restaurant getRestaurantById(int restaurantId) {
        return restaurants.get(restaurantId);
    }
    
    public List<Restaurant> getAllRestaurants() {
        return new ArrayList<>(restaurants.values());
    }
    
    public List<Restaurant> getRestaurantsByCity(String city) {
        List<Restaurant> result = new ArrayList<>();
        for (Restaurant restaurant : restaurants.values()) {
            if (restaurant.getCity().equalsIgnoreCase(city)) {
                result.add(restaurant);
            }
        }
        return result;
    }
    
    public boolean deleteRestaurant(int restaurantId) {
        return restaurants.remove(restaurantId) != null;
    }
    
    public void displayRestaurants() {
        System.out.println("\n=== РЕСТОРАНЫ ===");
        for (Restaurant restaurant : restaurants.values()) {
            System.out.printf("%d. %s\n", restaurant.getRestaurantId(), restaurant);
        }
        System.out.println();
    }
}
