package com.edaizpechi.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Модель заказа
 */
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum OrderStatus {
        ПРИНЯТ("принят"),
        ГОТОВИТСЯ("готовится"), 
        В_ДОСТАВКЕ("в доставке"),
        ВЫПОЛНЕН("выполнен"),
        ОТМЕНЕН("отменен");
        
        private final String displayName;
        
        OrderStatus(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    public enum PaymentMethod {
        КАРТА("карта"),
        НАЛИЧНЫЕ("наличные"),
        ОНЛАЙН("онлайн");
        
        private final String displayName;
        
        PaymentMethod(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private int orderId;
    private int clientId;
    private LocalDateTime orderDate;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private String deliveryAddress;
    private PaymentMethod paymentMethod;
    private String paymentStatus;
    private List<OrderDetail> orderDetails;
    
    public Order() {
        this.orderDetails = new ArrayList<>();
        this.orderDate = LocalDateTime.now();
        this.status = OrderStatus.ПРИНЯТ;
        this.totalAmount = BigDecimal.ZERO;
    }
    
    public Order(int orderId, int clientId, String deliveryAddress, PaymentMethod paymentMethod) {
        this();
        this.orderId = orderId;
        this.clientId = clientId;
        this.deliveryAddress = deliveryAddress;
        this.paymentMethod = paymentMethod;
    }
    
    // Getters and Setters
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    
    public List<OrderDetail> getOrderDetails() { return orderDetails; }
    public void setOrderDetails(List<OrderDetail> orderDetails) { this.orderDetails = orderDetails; }
    
    public void addOrderDetail(OrderDetail detail) {
        this.orderDetails.add(detail);
        recalculateTotal();
    }
    
    public void recalculateTotal() {
        this.totalAmount = orderDetails.stream()
            .map(detail -> detail.getPriceAtOrder().multiply(BigDecimal.valueOf(detail.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Override
    public String toString() {
        return String.format("Заказ №%d от %s - %s руб. [%s]", 
                           orderId, orderDate.toLocalDate(), totalAmount, status);
    }
}