package org.example.service;

import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.ArrayList;

@Service
public class NotificationService {
    
    private final ConcurrentHashMap<Long, List<String>> userNotifications = new ConcurrentHashMap<>();
    
    public void sendNotification(Long userId, String message) {
        userNotifications.computeIfAbsent(userId, k -> new ArrayList<>()).add(message);
        System.out.println("Notification sent to user " + userId + ": " + message);
    }
    
    public void sendCourseCompletionNotification(Long userId, String courseTitle) {
        String message = "Congratulations! You have completed the course: " + courseTitle;
        sendNotification(userId, message);
    }
    
    public void sendPaymentSuccessNotification(Long userId, String courseTitle, String amount) {
        String message = "Payment successful! You can now access the course: " + courseTitle + " (Amount: " + amount + ")";
        sendNotification(userId, message);
    }
    
    public void sendCoursePublishedNotification(Long teacherId, String courseTitle) {
        String message = "Your course '" + courseTitle + "' has been published successfully!";
        sendNotification(teacherId, message);
    }
    
    public List<String> getUserNotifications(Long userId) {
        return userNotifications.getOrDefault(userId, new ArrayList<>());
    }
    
    public void clearUserNotifications(Long userId) {
        userNotifications.remove(userId);
    }
    
    public void markNotificationAsRead(Long userId, int notificationIndex) {
        List<String> notifications = userNotifications.get(userId);
        if (notifications != null && notificationIndex >= 0 && notificationIndex < notifications.size()) {
            System.out.println("Notification marked as read for user " + userId + " at index " + notificationIndex);
        }
    }
}
