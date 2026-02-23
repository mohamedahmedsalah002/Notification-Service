package com.example.Notification.Service.controller;

import com.example.Notification.Service.model.dto.NotificationDto;
import com.example.Notification.Service.model.dto.WebhookNotifyRequest;
import com.example.Notification.Service.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/webhooks/notify")
    public ResponseEntity<NotificationDto> sendWebhookNotification(@Valid @RequestBody WebhookNotifyRequest request) {
        log.info("Received webhook notify request for userId: {}", request.getUserId());
        NotificationDto dto = notificationService.sendWebhookNotification(request);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/notifications/user/{userId}")
    public ResponseEntity<List<NotificationDto>> getUserNotifications(@PathVariable UUID userId) {
        log.info("Fetching notifications for user: {}", userId);
        List<NotificationDto> notifications = notificationService.getNotificationsByUserId(userId);
        return ResponseEntity.ok(notifications);
    }

    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<NotificationDto> markAsRead(@PathVariable Long id) {
        log.info("Marking notification as read: {}", id);
        NotificationDto dto = notificationService.markAsRead(id);
        return ResponseEntity.ok(dto);
    }
}
