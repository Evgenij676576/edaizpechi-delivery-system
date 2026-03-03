package com.edaizpechi.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Модель акции/промокода
 */
public class Promotion implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int promoId;
    private String promoCode;
    private int discountPercent;
    private LocalDate validFrom;
    private LocalDate validTo;
    private BigDecimal minOrderAmount;
    
    public Promotion() {}
    
    public Promotion(int promoId, String promoCode, int discountPercent, 
                    LocalDate validFrom, LocalDate validTo, BigDecimal minOrderAmount) {
        this.promoId = promoId;
        this.promoCode = promoCode;
        this.discountPercent = discountPercent;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.minOrderAmount = minOrderAmount;
    }
    
    // Getters and Setters
    public int getPromoId() { return promoId; }
    public void setPromoId(int promoId) { this.promoId = promoId; }
    
    public String getPromoCode() { return promoCode; }
    public void setPromoCode(String promoCode) { this.promoCode = promoCode; }
    
    public int getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(int discountPercent) { this.discountPercent = discountPercent; }
    
    public LocalDate getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }
    
    public LocalDate getValidTo() { return validTo; }
    public void setValidTo(LocalDate validTo) { this.validTo = validTo; }
    
    public BigDecimal getMinOrderAmount() { return minOrderAmount; }
    public void setMinOrderAmount(BigDecimal minOrderAmount) { this.minOrderAmount = minOrderAmount; }
    
    public boolean isValid() {
        LocalDate now = LocalDate.now();
        return !now.isBefore(validFrom) && !now.isAfter(validTo);
    }
    
    public boolean isApplicable(BigDecimal orderAmount) {
        return isValid() && orderAmount.compareTo(minOrderAmount) >= 0;
    }
    
    public BigDecimal calculateDiscount(BigDecimal orderAmount) {
        if (!isApplicable(orderAmount)) {
            return BigDecimal.ZERO;
        }
        return orderAmount.multiply(BigDecimal.valueOf(discountPercent))
                         .divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    @Override
    public String toString() {
        return String.format("%s: -%d%% (от %.2f руб.) до %s", 
                           promoCode, discountPercent, minOrderAmount, validTo);
    }
}
