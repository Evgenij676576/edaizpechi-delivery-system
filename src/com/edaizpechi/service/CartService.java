package com.edaizpechi.service;

import com.edaizpechi.model.Cart;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Сервис для работы с корзиной покупок
 */
public class CartService {
    private List<Cart> carts;
    private int nextId;
    
    public CartService() {
        this.carts = new ArrayList<>();
        this.nextId = 1;
    }
    
    public List<Cart> getAllCarts() {
        return new ArrayList<>(carts);
    }
    
    public Optional<Cart> getCartById(int id) {
        return carts.stream()
                .filter(c -> c.getCartId() == id)
                .findFirst();
    }
    
    public List<Cart> getCartByClientId(int clientId) {
        return carts.stream()
                .filter(c -> c.getClientId() == clientId)
                .collect(Collectors.toList());
    }
    
    public void addToCart(Cart cart) {
        if (cart.getCartId() == 0) {
            cart.setCartId(nextId++);
        }
        
        // Проверяем, есть ли уже такое блюдо в корзине клиента
        Optional<Cart> existing = carts.stream()
                .filter(c -> c.getClientId() == cart.getClientId() && c.getDishId() == cart.getDishId())
                .findFirst();
        
        if (existing.isPresent()) {
            // Увеличиваем количество
            Cart existingCart = existing.get();
            existingCart.setQuantity(existingCart.getQuantity() + cart.getQuantity());
            updateCart(existingCart);
        } else {
            carts.add(cart);
        }
    }
    
    public void updateCart(Cart cart) {
        for (int i = 0; i < carts.size(); i++) {
            if (carts.get(i).getCartId() == cart.getCartId()) {
                carts.set(i, cart);
                break;
            }
        }
    }
    
    public void removeFromCart(int cartId) {
        carts.removeIf(c -> c.getCartId() == cartId);
    }
    
    public void clearCart(int clientId) {
        carts.removeIf(c -> c.getClientId() == clientId);
    }
    
    public int getCartItemCount(int clientId) {
        return getCartByClientId(clientId).stream()
                .mapToInt(Cart::getQuantity)
                .sum();
    }
    
    public List<Cart> getCarts() {
        return carts;
    }
    
    public void setCarts(List<Cart> carts) {
        this.carts = carts;
        if (!carts.isEmpty()) {
            this.nextId = carts.stream()
                    .mapToInt(Cart::getCartId)
                    .max()
                    .orElse(0) + 1;
        }
    }
}
