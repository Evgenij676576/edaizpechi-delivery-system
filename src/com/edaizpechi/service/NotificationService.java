package com.edaizpechi.service;

import com.edaizpechi.model.Notification;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Сервис для работы с уведомлениями
 */
public class NotificationService {
    private List<Notification> notifications;
    private int nextId;
    
    public NotificationService() {
        this.notifications = new ArrayList<>();
        this.nextId = 1;
    }
    
    public List<Notification> getAllNotifications() {
        return new ArrayList<>(notifications);
    }
    
    public Optional<Notification> getNotificationById(int id) {
        return notifications.stream()
                .filter(n -> n.getNotificationId() == id)
                .findFirst();
    }
    
    public List<Notification> getNotificationsByClientId(int clientId) {
        return notifications.stream()
                .filter(n -> n.getClientId() == clientId)
                .collect(Collectors.toList());
    }
    
    public List<Notification> getUnreadNotifications(int clientId) {
        return notifications.stream()
                .filter(n -> n.getClientId() == clientId && !n.isRead())
                .collect(Collectors.toList());
    }
    
    public int getUnreadCount(int clientId) {
        return (int) notifications.stream()
                .filter(n -> n.getClientId() == clientId && !n.isRead())
                .count();
    }
    
    public void addNotification(Notification notification) {
        if (notification.getNotificationId() == 0) {
            notification.setNotificationId(nextId++);
        }
        notifications.add(notification);
    }
    
    public void sendNotification(int clientId, Notification.NotificationType type, String message) {
        Notification notification = new Notification(0, clientId, type, message);
        addNotification(notification);
    }
    
    public void markAsRead(int notificationId) {
        getNotificationById(notificationId).ifPresent(notification -> {
            notification.setRead(true);
            updateNotification(notification);
        });
    }
    
    public void markAllAsRead(int clientId) {
        notifications.stream()
                .filter(n -> n.getClientId() == clientId && !n.isRead())
                .forEach(n -> {
                    n.setRead(true);
                    updateNotification(n);
                });
    }
    
    public void updateNotification(Notification notification) {
        for (int i = 0; i < notifications.size(); i++) {
            if (notifications.get(i).getNotificationId() == notification.getNotificationId()) {
                notifications.set(i, notification);
                break;
            }
        }
    }
    
    public void deleteNotification(int id) {
        notifications.removeIf(n -> n.getNotificationId() == id);
    }
    
    public List<Notification> getNotifications() {
        return notifications;
    }
    
    public void setNotifications(List<Notification> notifications) {
        this.notifications = notifications;
        if (!notifications.isEmpty()) {
            this.nextId = notifications.stream()
                    .mapToInt(Notification::getNotificationId)
                    .max()
                    .orElse(0) + 1;
        }
    }
}
