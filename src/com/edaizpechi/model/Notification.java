package com.edaizpechi.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Модель уведомления для клиента
 */
public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum NotificationType {
        ЗАКАЗ("заказ"),
        ДОСТАВКА("доставка"),
        АКЦИЯ("акция"),
        СИСТЕМА("система");
        
        private final String displayName;
        
        NotificationType(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private int notificationId;
    private int clientId;
    private NotificationType type;
    private String message;
    private LocalDateTime sentAt;
    private boolean isRead;
    
    public Notification() {
        this.sentAt = LocalDateTime.now();
        this.isRead = false;
    }
    
    public Notification(int notificationId, int clientId, NotificationType type, String message) {
        this.notificationId = notificationId;
        this.clientId = clientId;
        this.type = type;
        this.message = message;
        this.sentAt = LocalDateTime.now();
        this.isRead = false;
    }
    
    // Getters and Setters
    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }
    
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    
    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    
    @Override
    public String toString() {
        return String.format("[%s] %s - %s %s", 
                           type, message, sentAt.toLocalDate(), isRead ? "(прочитано)" : "");
    }
}
