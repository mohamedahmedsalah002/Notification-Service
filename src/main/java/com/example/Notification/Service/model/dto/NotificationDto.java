package com.example.Notification.Service.model.dto;

import com.example.Notification.Service.model.entity.Notification.NotificationStatus;
import com.example.Notification.Service.model.entity.Notification.NotificationType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDto {

    private Long notificationId;
    private UUID userId;
    private NotificationType type;
    private String message;
    private NotificationStatus status;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
    private String webhookUrl;
}
