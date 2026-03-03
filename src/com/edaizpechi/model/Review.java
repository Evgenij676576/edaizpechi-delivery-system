package com.edaizpechi.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Модель отзыва
 */
public class Review implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int reviewId;
    private int orderId;
    private int rating; // 1-5
    private String comment;
    private LocalDate reviewDate;
    
    public Review() {}
    
    public Review(int reviewId, int orderId, int rating, String comment) {
        this.reviewId = reviewId;
        this.orderId = orderId;
        this.rating = rating;
        this.comment = comment;
        this.reviewDate = LocalDate.now();
    }
    
    // Getters and Setters
    public int getReviewId() { return reviewId; }
    public void setReviewId(int reviewId) { this.reviewId = reviewId; }
    
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    
    public int getRating() { return rating; }
    public void setRating(int rating) { 
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Рейтинг должен быть от 1 до 5");
        }
        this.rating = rating; 
    }
    
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    
    public LocalDate getReviewDate() { return reviewDate; }
    public void setReviewDate(LocalDate reviewDate) { this.reviewDate = reviewDate; }
    
    public String getRatingStars() {
        return "★".repeat(rating) + "☆".repeat(5 - rating);
    }
    
    @Override
    public String toString() {
        return String.format("Отзыв на заказ №%d: %s - %s", 
                           orderId, getRatingStars(), comment);
    }
}
