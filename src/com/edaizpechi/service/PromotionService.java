package com.edaizpechi.service;

import com.edaizpechi.model.Promotion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Сервис управления промокодами и акциями
 */
public class PromotionService {
    private Map<Integer, Promotion> promotions;
    private int nextPromoId;
    
    public PromotionService() {
        this.promotions = new HashMap<>();
        this.nextPromoId = 1;
        initializeDefaultPromotions();
    }
    
    private void initializeDefaultPromotions() {
        // Добавляем стандартные промокоды
        addPromotion("WELCOME10", 10, LocalDate.now(), LocalDate.now().plusMonths(1), new BigDecimal("500"));
        addPromotion("SUMMER20", 20, LocalDate.now(), LocalDate.now().plusMonths(3), new BigDecimal("1000"));
    }
    
    public int addPromotion(String promoCode, int discountPercent, LocalDate validFrom, 
                           LocalDate validTo, BigDecimal minOrderAmount) {
        Promotion promo = new Promotion(nextPromoId++, promoCode, discountPercent, 
                                       validFrom, validTo, minOrderAmount);
        promotions.put(promo.getPromoId(), promo);
        return promo.getPromoId();
    }
    
    /**
     * Применить промокод к заказу
     */
    public BigDecimal applyPromoCode(String promoCode, BigDecimal orderAmount) {
        Promotion promo = findByCode(promoCode);
        
        if (promo == null) {
            return orderAmount; // Промокод не найден
        }
        
        LocalDate now = LocalDate.now();
        if (now.isBefore(promo.getValidFrom()) || now.isAfter(promo.getValidTo())) {
            return orderAmount; // Промокод не действителен
        }
        
        if (orderAmount.compareTo(promo.getMinOrderAmount()) < 0) {
            return orderAmount; // Сумма заказа меньше минимальной
        }
        
        // Применяем скидку
        BigDecimal discount = orderAmount.multiply(
            new BigDecimal(promo.getDiscountPercent()).divide(new BigDecimal("100"))
        );
        
        return orderAmount.subtract(discount);
    }
    
    /**
     * Проверить валидность промокода
     */
    public String validatePromoCode(String promoCode, BigDecimal orderAmount) {
        Promotion promo = findByCode(promoCode);
        
        if (promo == null) {
            return "Промокод не найден";
        }
        
        LocalDate now = LocalDate.now();
        if (now.isBefore(promo.getValidFrom())) {
            return "Промокод еще не активен";
        }
        
        if (now.isAfter(promo.getValidTo())) {
            return "Промокод истек";
        }
        
        if (orderAmount.compareTo(promo.getMinOrderAmount()) < 0) {
            return "Минимальная сумма заказа: " + promo.getMinOrderAmount() + " ₽";
        }
        
        return "OK"; // Промокод валиден
    }
    
    private Promotion findByCode(String promoCode) {
        return promotions.values().stream()
            .filter(p -> p.getPromoCode().equalsIgnoreCase(promoCode))
            .findFirst()
            .orElse(null);
    }
    
    public List<Promotion> getAllPromotions() {
        return new ArrayList<>(promotions.values());
    }
    
    public List<Promotion> getActivePromotions() {
        LocalDate now = LocalDate.now();
        return promotions.values().stream()
            .filter(p -> !now.isBefore(p.getValidFrom()) && !now.isAfter(p.getValidTo()))
            .toList();
    }
    
    public Optional<Promotion> getPromotionById(int promoId) {
        return Optional.ofNullable(promotions.get(promoId));
    }
    
    public void deletePromotion(int promoId) {
        promotions.remove(promoId);
    }
}
