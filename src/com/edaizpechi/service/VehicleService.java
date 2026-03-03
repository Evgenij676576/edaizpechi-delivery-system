package com.edaizpechi.service;

import com.edaizpechi.model.Vehicle;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис управления транспортным парком
 */
public class VehicleService {
    private Map<Integer, Vehicle> vehicles;
    private int nextVehicleId;
    
    public VehicleService() {
        this.vehicles = new HashMap<>();
        this.nextVehicleId = 1;
    }
    
    public int addVehicle(String brand, String model, String registrationNumber, 
                         int year, BigDecimal fuelConsumption) {
        Vehicle vehicle = new Vehicle(nextVehicleId++, brand, model, registrationNumber, year);
        vehicle.setFuelConsumption(fuelConsumption);
        vehicle.setMileage(BigDecimal.ZERO);
        vehicle.setStatus(Vehicle.VehicleStatus.АКТИВЕН);
        vehicles.put(vehicle.getVehicleId(), vehicle);
        return vehicle.getVehicleId();
    }
    
    public Vehicle getVehicleById(int vehicleId) {
        return vehicles.get(vehicleId);
    }
    
    public List<Vehicle> getAllVehicles() {
        return new ArrayList<>(vehicles.values());
    }
    
    public List<Vehicle> getActiveVehicles() {
        return vehicles.values().stream()
                .filter(v -> v.getStatus() == Vehicle.VehicleStatus.АКТИВЕН)
                .collect(Collectors.toList());
    }
    
    public List<Vehicle> getVehiclesNeedingMaintenance() {
        return vehicles.values().stream()
                .filter(Vehicle::needsMaintenance)
                .collect(Collectors.toList());
    }
    
    /**
     * Обновление пробега
     */
    public void updateMileage(int vehicleId, BigDecimal additionalKm) {
        Vehicle vehicle = vehicles.get(vehicleId);
        if (vehicle != null) {
            BigDecimal newMileage = vehicle.getMileage().add(additionalKm);
            vehicle.setMileage(newMileage);
            
            // Проверка необходимости ТО (каждые 10000 км)
            if (newMileage.remainder(new BigDecimal("10000")).compareTo(BigDecimal.ZERO) == 0) {
                System.out.printf("Транспорт %s требует ТО!\n", vehicle.getFullName());
            }
        }
    }
    
    /**
     * Регистрация ТО
     */
    public void registerMaintenance(int vehicleId, LocalDate maintenanceDate) {
        Vehicle vehicle = vehicles.get(vehicleId);
        if (vehicle != null) {
            vehicle.setLastMaintenanceDate(maintenanceDate);
            vehicle.setNextMaintenanceDate(maintenanceDate.plusMonths(6));
            System.out.printf("ТО зарегистрировано для %s\n", vehicle.getFullName());
        }
    }
    
    /**
     * Изменение статуса транспорта
     */
    public boolean updateVehicleStatus(int vehicleId, Vehicle.VehicleStatus newStatus) {
        Vehicle vehicle = vehicles.get(vehicleId);
        if (vehicle != null) {
            vehicle.setStatus(newStatus);
            System.out.printf("Транспорт %s: статус изменен на '%s'\n", 
                            vehicle.getFullName(), newStatus);
            return true;
        }
        return false;
    }
    
    /**
     * Расчет расхода топлива
     */
    public BigDecimal calculateFuelCost(int vehicleId, BigDecimal distance, BigDecimal fuelPrice) {
        Vehicle vehicle = vehicles.get(vehicleId);
        if (vehicle == null || vehicle.getFuelConsumption() == null) {
            return BigDecimal.ZERO;
        }
        
        // Расход = (расстояние / 100) * расход_на_100км * цена_топлива
        BigDecimal fuelUsed = distance.divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP)
                                     .multiply(vehicle.getFuelConsumption());
        return fuelUsed.multiply(fuelPrice);
    }
    
    /**
     * Получение статистики по транспорту
     */
    public Map<String, Object> getVehicleStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("total", vehicles.size());
        stats.put("active", getActiveVehicles().size());
        stats.put("needMaintenance", getVehiclesNeedingMaintenance().size());
        
        BigDecimal totalMileage = vehicles.values().stream()
                .map(Vehicle::getMileage)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalMileage", totalMileage);
        
        return stats;
    }
    
    public boolean deleteVehicle(int vehicleId) {
        return vehicles.remove(vehicleId) != null;
    }
    
    public void displayVehicleStatus() {
        System.out.println("\n=== ТРАНСПОРТНЫЙ ПАРК ===");
        for (Vehicle vehicle : vehicles.values()) {
            System.out.printf("%d. %s\n", vehicle.getVehicleId(), vehicle);
            
            if (vehicle.needsMaintenance()) {
                System.out.printf("   ВНИМАНИЕ: Требуется ТО до %s\n", 
                                vehicle.getNextMaintenanceDate());
            }
        }
        
        Map<String, Object> stats = getVehicleStatistics();
        System.out.printf("\nВсего ТС: %d, Активных: %d, Требуют ТО: %d\n",
                        stats.get("total"), stats.get("active"), stats.get("needMaintenance"));
        System.out.printf("Общий пробег: %.0f км\n", stats.get("totalMileage"));
        System.out.println("=========================\n");
    }
}
