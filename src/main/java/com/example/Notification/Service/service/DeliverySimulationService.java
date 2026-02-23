package com.example.Notification.Service.service;

import com.example.Notification.Service.model.entity.Notification.NotificationType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Simulates email and SMS delivery by logging to console.
 */
@Service
@Slf4j
public class DeliverySimulationService {

    public void simulateDelivery(NotificationType type, String message, UUID userId) {
        log.info("========== EMAIL SIMULATION ==========");
        log.info("To: user-{}@example.com", userId);
        log.info("Subject: [{}] Notification from VRBank", type);
        log.info("Body: {}", message);
        log.info("======================================");

        log.info("========== SMS SIMULATION ===========");
        log.info("To: +1-XXX-XXX-XXXX (user: {})", userId);
        log.info("Message: {}", truncateForSms(message, 160));
        log.info("=====================================");
    }

    private String truncateForSms(String message, int maxLength) {
        if (message == null) return "";
        return message.length() <= maxLength ? message : message.substring(0, maxLength) + "...";
    }
}
