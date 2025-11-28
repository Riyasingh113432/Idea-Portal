package com.example.ideaapp.repository;

import com.example.ideaapp.model.Notification;
import com.example.ideaapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
}
