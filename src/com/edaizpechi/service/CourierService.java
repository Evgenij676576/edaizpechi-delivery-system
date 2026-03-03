package com.edaizpechi.service;

import com.edaizpechi.model.Courier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Сервис для работы с курьерами
 */
public class CourierService {
    private List<Courier> couriers;
    private int nextId;
    
    public CourierService() {
        this.couriers = new ArrayList<>();
        this.nextId = 1;
        initializeTestData();
    }
    
    private void initializeTestData() {
        addCourier(new Courier(nextId++, "Смирнов", "Дмитрий", "+79051234567", "Велосипед"));
        addCourier(new Courier(nextId++, "Кузнецов", "Алексей", "+79052345678", "Мотоцикл"));
        addCourier(new Courier(nextId++, "Попов", "Сергей", "+79053456789", "Автомобиль"));
    }
    
    public List<Courier> getAllCouriers() {
        return new ArrayList<>(couriers);
    }
    
    public Optional<Courier> getCourierById(int id) {
        return couriers.stream()
                .filter(c -> c.getCourierId() == id)
                .findFirst();
    }
    
    public List<Courier> getAvailableCouriers() {
        return couriers.stream()
                .filter(c -> c.getStatus() == Courier.CourierStatus.СВОБОДЕН)
                .collect(Collectors.toList());
    }
    
    public void addCourier(Courier courier) {
        if (courier.getCourierId() == 0) {
            courier.setCourierId(nextId++);
        }
        couriers.add(courier);
    }
    
    public void updateCourier(Courier courier) {
        for (int i = 0; i < couriers.size(); i++) {
            if (couriers.get(i).getCourierId() == courier.getCourierId()) {
                couriers.set(i, courier);
                break;
            }
        }
    }
    
    public void deleteCourier(int id) {
        couriers.removeIf(c -> c.getCourierId() == id);
    }
    
    public void setCourierStatus(int courierId, Courier.CourierStatus status) {
        getCourierById(courierId).ifPresent(courier -> {
            courier.setStatus(status);
            updateCourier(courier);
        });
    }
    
    public List<Courier> getCouriers() {
        return couriers;
    }
    
    public void setCouriers(List<Courier> couriers) {
        this.couriers = couriers;
        if (!couriers.isEmpty()) {
            this.nextId = couriers.stream()
                    .mapToInt(Courier::getCourierId)
                    .max()
                    .orElse(0) + 1;
        }
    }
}
