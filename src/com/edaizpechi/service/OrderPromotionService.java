package com.edaizpechi.service;

import com.edaizpechi.model.OrderPromotion;
import com.edaizpechi.model.Promotion;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Сервис для работы с применением промокодов к заказам
 */
public class OrderPromotionService {
    private List<OrderPromotion> orderPromotions;
    private int nextId;
    private PromotionService promotionService;
    
    public OrderPromotionService(PromotionService promotionService) {
        this.orderPromotions = new ArrayList<>();
        this.nextId = 1;
        this.promotionService = promotionService;
    }
    
    public List<OrderPromotion> getAllOrderPromotions() {
        return new ArrayList<>(orderPromotions);
    }
    
    public Optional<OrderPromotion> getOrderPromotionById(int id) {
        return orderPromotions.stream()
                .filter(op -> op.getOrderPromoId() == id)
                .findFirst();
    }
    
    public List<OrderPromotion> getOrderPromotionsByOrderId(int orderId) {
        return orderPromotions.stream()
                .filter(op -> op.getOrderId() == orderId)
                .collect(Collectors.toList());
    }
    
    public BigDecimal getTotalDiscountForOrder(int orderId) {
        return orderPromotions.stream()
                .filter(op -> op.getOrderId() == orderId)
                .map(OrderPromotion::getDiscountApplied)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public void applyPromotionToOrder(int orderId, int promoId, BigDecimal orderAmount) {
        Optional<Promotion> promoOpt = promotionService.getPromotionById(promoId);
        
        if (promoOpt.isPresent()) {
            Promotion promo = promoOpt.get();
            
            // Проверяем минимальную сумму заказа
            if (orderAmount.compareTo(promo.getMinOrderAmount()) >= 0) {
                // Рассчитываем скидку
                BigDecimal discount = orderAmount
                        .multiply(BigDecimal.valueOf(promo.getDiscountPercent()))
                        .divide(BigDecimal.valueOf(100));
                
                OrderPromotion orderPromo = new OrderPromotion(0, orderId, promoId, discount);
                addOrderPromotion(orderPromo);
            }
        }
    }
    
    public void addOrderPromotion(OrderPromotion orderPromotion) {
        if (orderPromotion.getOrderPromoId() == 0) {
            orderPromotion.setOrderPromoId(nextId++);
        }
        orderPromotions.add(orderPromotion);
    }
    
    public void removeOrderPromotion(int orderPromoId) {
        orderPromotions.removeIf(op -> op.getOrderPromoId() == orderPromoId);
    }
    
    public List<OrderPromotion> getOrderPromotions() {
        return orderPromotions;
    }
    
    public void setOrderPromotions(List<OrderPromotion> orderPromotions) {
        this.orderPromotions = orderPromotions;
        if (!orderPromotions.isEmpty()) {
            this.nextId = orderPromotions.stream()
                    .mapToInt(OrderPromotion::getOrderPromoId)
                    .max()
                    .orElse(0) + 1;
        }
    }
}
