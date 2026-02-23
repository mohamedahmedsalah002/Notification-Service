package com.example.Notification.Service.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebhookNotifyRequest {

    @NotNull(message = "User ID is required")
    private UUID userId;

    @NotBlank(message = "Message is required")
    private String message;

    private String webhookUrl;
}
