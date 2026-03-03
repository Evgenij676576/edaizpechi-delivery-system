package com.edaizpechi.service;

import com.edaizpechi.model.Cooking;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Сервис для управления процессом приготовления
 */
public class CookingService {
    private List<Cooking> cookings;
    private int nextId;
    
    public CookingService() {
        this.cookings = new ArrayList<>();
        this.nextId = 1;
    }
    
    public List<Cooking> getAllCookings() {
        return new ArrayList<>(cookings);
    }
    
    public Optional<Cooking> getCookingById(int id) {
        return cookings.stream()
                .filter(c -> c.getCookingId() == id)
                .findFirst();
    }
    
    public Optional<Cooking> getCookingByOrderId(int orderId) {
        return cookings.stream()
                .filter(c -> c.getOrderId() == orderId)
                .findFirst();
    }
    
    public List<Cooking> getCookingsByRestaurant(int restaurantId) {
        return cookings.stream()
                .filter(c -> c.getRestaurantId() == restaurantId)
                .collect(Collectors.toList());
    }
    
    public List<Cooking> getCookingsByStatus(Cooking.CookStatus status) {
        return cookings.stream()
                .filter(c -> c.getCookStatus() == status)
                .collect(Collectors.toList());
    }
    
    public void addCooking(Cooking cooking) {
        if (cooking.getCookingId() == 0) {
            cooking.setCookingId(nextId++);
        }
        cookings.add(cooking);
    }
    
    public void updateCooking(Cooking cooking) {
        for (int i = 0; i < cookings.size(); i++) {
            if (cookings.get(i).getCookingId() == cooking.getCookingId()) {
                cookings.set(i, cooking);
                break;
            }
        }
    }
    
    public void startCooking(int cookingId) {
        getCookingById(cookingId).ifPresent(cooking -> {
            cooking.setStartTime(LocalDateTime.now());
            cooking.setCookStatus(Cooking.CookStatus.ГОТОВИТСЯ);
            updateCooking(cooking);
        });
    }
    
    public void completeCooking(int cookingId) {
        getCookingById(cookingId).ifPresent(cooking -> {
            cooking.setEndTime(LocalDateTime.now());
            cooking.setCookStatus(Cooking.CookStatus.ГОТОВО);
            updateCooking(cooking);
        });
    }
    
    public void cancelCooking(int cookingId) {
        getCookingById(cookingId).ifPresent(cooking -> {
            cooking.setCookStatus(Cooking.CookStatus.ОТМЕНЕНО);
            updateCooking(cooking);
        });
    }
    
    public List<Cooking> getCookings() {
        return cookings;
    }
    
    public void setCookings(List<Cooking> cookings) {
        this.cookings = cookings;
        if (!cookings.isEmpty()) {
            this.nextId = cookings.stream()
                    .mapToInt(Cooking::getCookingId)
                    .max()
                    .orElse(0) + 1;
        }
    }
}
