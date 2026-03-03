package com.edaizpechi.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Модель активности пользователя (логирование действий)
 */
public class UserActivity implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int activityId;
    private int clientId;
    private String action;
    private String details;
    private LocalDateTime timestamp;
    
    public UserActivity() {
        this.timestamp = LocalDateTime.now();
    }
    
    public UserActivity(int activityId, int clientId, String action, String details) {
        this.activityId = activityId;
        this.clientId = clientId;
        this.action = action;
        this.details = details;
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public int getActivityId() { return activityId; }
    public void setActivityId(int activityId) { this.activityId = activityId; }
    
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    @Override
    public String toString() {
        return String.format("[%s] Клиент №%d: %s - %s", 
                           timestamp, clientId, action, details);
    }
}
