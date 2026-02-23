package com.example.Notification.Service.repository;

import com.example.Notification.Service.model.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdOrderByTimestampDesc(UUID userId);

    List<Notification> findByUserIdAndStatusOrderByTimestampDesc(UUID userId, Notification.NotificationStatus status);
}
