package com.example.Notification.Service.event.consumer;

import com.example.Notification.Service.event.model.AccountCreatedEvent;
import com.example.Notification.Service.event.model.CreateUserEvent;
import com.example.Notification.Service.event.model.TransactionCompletedEvent;
import com.example.Notification.Service.model.entity.Notification.NotificationType;
import com.example.Notification.Service.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationKafkaConsumer {

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    private static final UUID PLACEHOLDER_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @KafkaListener(topics = "user.created", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeUserCreated(String message) {
        try {
            CreateUserEvent event = objectMapper.readValue(message, CreateUserEvent.class);
            log.info("Received user.created event: {}", event.getEventId());

            CreateUserEvent.UserEventData data = event.getData();
            if (data != null && data.getUserId() != null) {
                String msg = String.format("Welcome! Your account has been created. Username: %s, Email: %s",
                        data.getUsername(), data.getEmail());
                notificationService.createNotification(data.getUserId(), NotificationType.USER_CREATED, msg);
            }
        } catch (Exception e) {
            log.error("Failed to process user.created event", e);
        }
    }

    @KafkaListener(topics = "account.created", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeAccountCreated(String message) {
        try {
            AccountCreatedEvent event = objectMapper.readValue(message, AccountCreatedEvent.class);
            log.info("Received account.created event: {}", event.getEventId());

            AccountCreatedEvent.AccountEventData data = event.getData();
            if (data != null && data.getUserId() != null) {
                String msg = String.format("Your account #%d has been created. Type: %s",
                        data.getAccountId(), data.getAccountType() != null ? data.getAccountType() : "standard");
                notificationService.createNotification(data.getUserId(), NotificationType.ACCOUNT_CREATED, msg);
            } else if (data != null && data.getAccountId() != null) {
                String msg = String.format("Account #%d has been created.", data.getAccountId());
                notificationService.createNotification(PLACEHOLDER_USER_ID, NotificationType.ACCOUNT_CREATED, msg);
            }
        } catch (Exception e) {
            log.error("Failed to process account.created event", e);
        }
    }

    @KafkaListener(topics = "transaction.completed", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeTransactionCompleted(String message) {
        try {
            TransactionCompletedEvent event = objectMapper.readValue(message, TransactionCompletedEvent.class);
            log.info("Received transaction.completed event: {}", event.getEventId());

            TransactionCompletedEvent.TransactionEventData data = event.getData();
            if (data != null) {
                String msg = String.format("Transaction #%d completed. %s: %.2f from account %d to account %d",
                        data.getTransactionId(),
                        data.getTransactionType(),
                        data.getAmount(),
                        data.getFromAccount(),
                        data.getToAccount());
                // Transaction event has no userId; use placeholder. In production, map accountId to userId.
                notificationService.createNotification(PLACEHOLDER_USER_ID, NotificationType.TRANSACTION_COMPLETED, msg);
            }
        } catch (Exception e) {
            log.error("Failed to process transaction.completed event", e);
        }
    }
}
