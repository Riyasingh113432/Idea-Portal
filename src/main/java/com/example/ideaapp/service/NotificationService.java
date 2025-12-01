package com.example.ideaapp.service;

import com.example.ideaapp.model.Notification;
import com.example.ideaapp.model.User;
import com.example.ideaapp.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public void notify(User user, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setMessage(message);
        notificationRepository.save(n);
    }

    public List<Notification> getNotificationsFor(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public boolean hasUnreadNotifications(User user) {
        // For now, we'll consider any notifications as "unread"
        // You can extend this by adding a 'read' field to Notification model
        List<Notification> notifications = getNotificationsFor(user);
        return !notifications.isEmpty();
    }
}
