package com.example.Notification.Service.service;

import com.example.Notification.Service.model.dto.NotificationDto;
import com.example.Notification.Service.model.dto.WebhookNotifyRequest;
import com.example.Notification.Service.model.entity.Notification;
import com.example.Notification.Service.mapper.NotificationMapper;
import com.example.Notification.Service.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final DeliverySimulationService deliverySimulationService;
    private final WebhookDeliveryService webhookDeliveryService;

    @Transactional
    public NotificationDto createNotification(UUID userId, Notification.NotificationType type, String message) {
        Notification notification = Notification.builder()
                .userId(userId)
                .type(type)
                .message(message)
                .status(Notification.NotificationStatus.UNREAD)
                .build();
        Notification saved = notificationRepository.save(notification);
        log.info("Created notification: id={}, userId={}, type={}", saved.getNotificationId(), userId, type);

        // Simulate email/SMS delivery
        deliverySimulationService.simulateDelivery(type, message, userId);

        return notificationMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> getNotificationsByUserId(UUID userId) {
        List<Notification> notifications = notificationRepository.findByUserIdOrderByTimestampDesc(userId);
        return notificationMapper.toDtoList(notifications);
    }

    @Transactional
    public NotificationDto markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + notificationId));
        notification.setStatus(Notification.NotificationStatus.READ);
        Notification updated = notificationRepository.save(notification);
        log.info("Marked notification as read: id={}", notificationId);
        return notificationMapper.toDto(updated);
    }

    @Transactional
    public NotificationDto sendWebhookNotification(WebhookNotifyRequest request) {
        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .type(Notification.NotificationType.WEBHOOK)
                .message(request.getMessage())
                .status(Notification.NotificationStatus.UNREAD)
                .webhookUrl(request.getWebhookUrl())
                .build();
        Notification saved = notificationRepository.save(notification);

        // Deliver webhook
        boolean delivered = webhookDeliveryService.deliver(request.getWebhookUrl(), request.getMessage(), request.getUserId());
        saved.setStatus(delivered ? Notification.NotificationStatus.DELIVERED : Notification.NotificationStatus.FAILED);
        notificationRepository.save(saved);

        return notificationMapper.toDto(saved);
    }
}
