package com.edaizpechi.service;

import com.edaizpechi.model.UserActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Сервис для логирования активности пользователей
 */
public class UserActivityService {
    private List<UserActivity> activities;
    private int nextId;
    
    public UserActivityService() {
        this.activities = new ArrayList<>();
        this.nextId = 1;
    }
    
    public List<UserActivity> getAllActivities() {
        return new ArrayList<>(activities);
    }
    
    public Optional<UserActivity> getActivityById(int id) {
        return activities.stream()
                .filter(a -> a.getActivityId() == id)
                .findFirst();
    }
    
    public List<UserActivity> getActivitiesByClientId(int clientId) {
        return activities.stream()
                .filter(a -> a.getClientId() == clientId)
                .collect(Collectors.toList());
    }
    
    public List<UserActivity> getActivitiesByAction(String action) {
        return activities.stream()
                .filter(a -> a.getAction().equalsIgnoreCase(action))
                .collect(Collectors.toList());
    }
    
    public void logActivity(int clientId, String action, String details) {
        UserActivity activity = new UserActivity(0, clientId, action, details);
        addActivity(activity);
    }
    
    public void addActivity(UserActivity activity) {
        if (activity.getActivityId() == 0) {
            activity.setActivityId(nextId++);
        }
        activities.add(activity);
    }
    
    public void clearOldActivities(int daysToKeep) {
        // Можно реализовать очистку старых записей
        // Пока оставим заглушку
    }
    
    public List<UserActivity> getActivities() {
        return activities;
    }
    
    public void setActivities(List<UserActivity> activities) {
        this.activities = activities;
        if (!activities.isEmpty()) {
            this.nextId = activities.stream()
                    .mapToInt(UserActivity::getActivityId)
                    .max()
                    .orElse(0) + 1;
        }
    }
}
