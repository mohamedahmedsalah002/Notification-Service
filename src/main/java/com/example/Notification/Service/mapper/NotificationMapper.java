package com.example.Notification.Service.mapper;

import com.example.Notification.Service.model.dto.NotificationDto;
import com.example.Notification.Service.model.entity.Notification;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class NotificationMapper {

    public NotificationDto toDto(Notification entity) {
        if (entity == null) {
            return null;
        }
        return NotificationDto.builder()
                .notificationId(entity.getNotificationId())
                .userId(entity.getUserId())
                .type(entity.getType())
                .message(entity.getMessage())
                .status(entity.getStatus())
                .timestamp(entity.getTimestamp())
                .webhookUrl(entity.getWebhookUrl())
                .build();
    }

    public List<NotificationDto> toDtoList(List<Notification> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}
