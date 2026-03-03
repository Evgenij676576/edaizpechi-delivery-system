package com.edaizpechi.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Модель транспортного средства
 */
public class Vehicle implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum VehicleStatus {
        АКТИВЕН("активен"),
        НА_РЕМОНТЕ("на ремонте"),
        НЕИСПРАВЕН("неисправен");
        
        private final String displayName;
        
        VehicleStatus(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private int vehicleId;
    private String brand; // марка
    private String model; // модель
    private String registrationNumber; // гос. номер
    private int year; // год выпуска
    private BigDecimal mileage; // пробег
    private LocalDate lastMaintenanceDate; // дата последнего ТО
    private LocalDate nextMaintenanceDate; // дата следующего ТО
    private VehicleStatus status;
    private BigDecimal fuelConsumption; // расход топлива л/100км
    
    public Vehicle() {}
    
    public Vehicle(int vehicleId, String brand, String model, String registrationNumber, int year) {
        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.registrationNumber = registrationNumber;
        this.year = year;
        this.mileage = BigDecimal.ZERO;
        this.status = VehicleStatus.АКТИВЕН;
    }
    
    // Getters and Setters
    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    
    public BigDecimal getMileage() { return mileage; }
    public void setMileage(BigDecimal mileage) { this.mileage = mileage; }
    
    public LocalDate getLastMaintenanceDate() { return lastMaintenanceDate; }
    public void setLastMaintenanceDate(LocalDate lastMaintenanceDate) { 
        this.lastMaintenanceDate = lastMaintenanceDate; 
    }
    
    public LocalDate getNextMaintenanceDate() { return nextMaintenanceDate; }
    public void setNextMaintenanceDate(LocalDate nextMaintenanceDate) { 
        this.nextMaintenanceDate = nextMaintenanceDate; 
    }
    
    public VehicleStatus getStatus() { return status; }
    public void setStatus(VehicleStatus status) { this.status = status; }
    
    public BigDecimal getFuelConsumption() { return fuelConsumption; }
    public void setFuelConsumption(BigDecimal fuelConsumption) { 
        this.fuelConsumption = fuelConsumption; 
    }
    
    public boolean needsMaintenance() {
        return nextMaintenanceDate != null && 
               nextMaintenanceDate.isBefore(LocalDate.now().plusDays(7));
    }
    
    public String getFullName() {
        return brand + " " + model + " (" + registrationNumber + ")";
    }
    
    @Override
    public String toString() {
        return String.format("%s %s [%s] - %s, пробег: %.0f км", 
                           brand, model, registrationNumber, status, mileage);
    }
}
