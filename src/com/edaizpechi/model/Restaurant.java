package com.edaizpechi.model;

import java.io.Serializable;

/**
 * Модель ресторана/точки приготовления
 */
public class Restaurant implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int restaurantId;
    private String name;
    private String address;
    private String city;
    private String phone;
    
    public Restaurant() {}
    
    public Restaurant(int restaurantId, String name, String address, String city, String phone) {
        this.restaurantId = restaurantId;
        this.name = name;
        this.address = address;
        this.city = city;
        this.phone = phone;
    }
    
    // Getters and Setters
    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    @Override
    public String toString() {
        return String.format("%s (%s) - %s, тел: %s", name, city, address, phone);
    }
}