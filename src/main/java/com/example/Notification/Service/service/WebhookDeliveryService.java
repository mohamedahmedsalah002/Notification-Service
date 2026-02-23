package com.example.Notification.Service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

/**
 * Delivers webhook notifications to external URLs.
 */
@Service
@Slf4j
public class WebhookDeliveryService {

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public boolean deliver(String webhookUrl, String message, UUID userId) {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            log.warn("Webhook URL is empty, skipping delivery for userId={}", userId);
            return false;
        }

        try {
            String payload = String.format(
                    "{\"userId\":\"%s\",\"message\":\"%s\",\"timestamp\":\"%s\"}",
                    userId,
                    message.replace("\"", "\\\""),
                    java.time.Instant.now().toString()
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(webhookUrl))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(5))
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            boolean success = response.statusCode() >= 200 && response.statusCode() < 300;

            log.info("Webhook delivery to {}: status={}, success={}", webhookUrl, response.statusCode(), success);
            return success;
        } catch (Exception e) {
            log.error("Webhook delivery failed for url={}, userId={}: {}", webhookUrl, userId, e.getMessage());
            return false;
        }
    }
}
