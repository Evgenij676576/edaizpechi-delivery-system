package com.edaizpechi.service;

import com.edaizpechi.model.Favorite;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Сервис для работы с избранными блюдами
 */
public class FavoriteService {
    private List<Favorite> favorites;
    private int nextId;
    
    public FavoriteService() {
        this.favorites = new ArrayList<>();
        this.nextId = 1;
    }
    
    public List<Favorite> getAllFavorites() {
        return new ArrayList<>(favorites);
    }
    
    public Optional<Favorite> getFavoriteById(int id) {
        return favorites.stream()
                .filter(f -> f.getFavoriteId() == id)
                .findFirst();
    }
    
    public List<Favorite> getFavoritesByClientId(int clientId) {
        return favorites.stream()
                .filter(f -> f.getClientId() == clientId)
                .collect(Collectors.toList());
    }
    
    public boolean isFavorite(int clientId, int dishId) {
        return favorites.stream()
                .anyMatch(f -> f.getClientId() == clientId && f.getDishId() == dishId);
    }
    
    public void addFavorite(Favorite favorite) {
        if (favorite.getFavoriteId() == 0) {
            favorite.setFavoriteId(nextId++);
        }
        
        // Проверяем, не добавлено ли уже
        if (!isFavorite(favorite.getClientId(), favorite.getDishId())) {
            favorites.add(favorite);
        }
    }
    
    public void removeFavorite(int favoriteId) {
        favorites.removeIf(f -> f.getFavoriteId() == favoriteId);
    }
    
    public void removeFavoriteByClientAndDish(int clientId, int dishId) {
        favorites.removeIf(f -> f.getClientId() == clientId && f.getDishId() == dishId);
    }
    
    public List<Favorite> getFavorites() {
        return favorites;
    }
    
    public void setFavorites(List<Favorite> favorites) {
        this.favorites = favorites;
        if (!favorites.isEmpty()) {
            this.nextId = favorites.stream()
                    .mapToInt(Favorite::getFavoriteId)
                    .max()
                    .orElse(0) + 1;
        }
    }
}
