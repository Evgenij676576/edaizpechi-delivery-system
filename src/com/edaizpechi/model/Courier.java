package com.edaizpechi.model;

import java.io.Serializable;

/**
 * Модель курьера
 */
public class Courier implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum CourierStatus {
        СВОБОДЕН("свободен"),
        ЗАНЯТ("занят"),
        НЕ_В_СМЕНЕ("не в смене");
        
        private final String displayName;
        
        CourierStatus(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private int courierId;
    private String family;
    private String name;
    private String phone;
    private String vehicleType;
    private CourierStatus status;
    
    public Courier() {
        this.status = CourierStatus.НЕ_В_СМЕНЕ;
    }
    
    public Courier(int courierId, String family, String name, String phone, String vehicleType) {
        this.courierId = courierId;
        this.family = family;
        this.name = name;
        this.phone = phone;
        this.vehicleType = vehicleType;
        this.status = CourierStatus.СВОБОДЕН;
    }
    
    // Getters and Setters
    public int getCourierId() { return courierId; }
    public void setCourierId(int courierId) { this.courierId = courierId; }
    
    public String getFamily() { return family; }
    public void setFamily(String family) { this.family = family; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    
    public CourierStatus getStatus() { return status; }
    public void setStatus(CourierStatus status) { this.status = status; }
    
    public String getFullName() {
        return family + " " + name;
    }
    
    @Override
    public String toString() {
        return String.format("Курьер: %s %s (%s) - %s", 
                           family, name, vehicleType, status);
    }
}
