package com.example.Notification.Service.event.consumer;

import com.example.Notification.Service.model.dto.NotificationDto;
import com.example.Notification.Service.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationKafkaConsumerTest {

    @Mock
    private NotificationService notificationService;

    private NotificationKafkaConsumer consumer;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        consumer = new NotificationKafkaConsumer(objectMapper, notificationService);
    }

    @Test
    void consumeUserCreated_createsNotification() throws Exception {
        UUID userId = UUID.randomUUID();
        String message = """
                {
                    "eventId": "550e8400-e29b-41d4-a716-446655440000",
                    "eventType": "USER_CREATED",
                    "timestamp": "2026-02-12T10:00:00",
                    "serviceName": "user-service",
                    "data": {
                        "userId": "%s",
                        "username": "alice",
                        "email": "alice@test.com"
                    }
                }
                """.formatted(userId);

        when(notificationService.createNotification(any(), any(), any()))
                .thenReturn(NotificationDto.builder().notificationId(1L).build());

        consumer.consumeUserCreated(message);

        ArgumentCaptor<UUID> userIdCaptor = ArgumentCaptor.forClass(UUID.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(notificationService, times(1)).createNotification(
                userIdCaptor.capture(),
                eq(com.example.Notification.Service.model.entity.Notification.NotificationType.USER_CREATED),
                messageCaptor.capture()
        );
        assertThat(userIdCaptor.getValue()).isEqualTo(userId);
        assertThat(messageCaptor.getValue()).contains("alice").contains("alice@test.com");
    }

    @Test
    void consumeAccountCreated_createsNotification() throws Exception {
        UUID userId = UUID.randomUUID();
        String message = """
                {
                    "eventId": "550e8400-e29b-41d4-a716-446655440001",
                    "eventType": "ACCOUNT_CREATED",
                    "timestamp": "2026-02-12T10:00:00",
                    "serviceName": "account-service",
                    "data": {
                        "accountId": 123,
                        "userId": "%s",
                        "accountType": "savings",
                        "createdAt": "2026-02-12T10:00:00"
                    }
                }
                """.formatted(userId);

        when(notificationService.createNotification(any(), any(), any()))
                .thenReturn(NotificationDto.builder().notificationId(2L).build());

        consumer.consumeAccountCreated(message);

        ArgumentCaptor<UUID> userIdCaptor = ArgumentCaptor.forClass(UUID.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(notificationService, times(1)).createNotification(
                userIdCaptor.capture(),
                eq(com.example.Notification.Service.model.entity.Notification.NotificationType.ACCOUNT_CREATED),
                messageCaptor.capture()
        );
        assertThat(userIdCaptor.getValue()).isEqualTo(userId);
        assertThat(messageCaptor.getValue()).contains("123").contains("savings");
    }

    @Test
    void consumeTransactionCompleted_createsNotification() throws Exception {
        String message = """
                {
                    "eventId": "550e8400-e29b-41d4-a716-446655440002",
                    "eventType": "TRANSACTION_COMPLETED",
                    "timestamp": "2026-02-12T10:00:00",
                    "serviceName": "transaction-service",
                    "data": {
                        "transactionId": 456,
                        "fromAccount": 1,
                        "toAccount": 2,
                        "amount": 100.50,
                        "transactionType": "TRANSFER",
                        "completedAt": "2026-02-12T10:00:00"
                    }
                }
                """;

        when(notificationService.createNotification(any(), any(), any()))
                .thenReturn(NotificationDto.builder().notificationId(3L).build());

        consumer.consumeTransactionCompleted(message);

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(notificationService, times(1)).createNotification(
                eq(UUID.fromString("00000000-0000-0000-0000-000000000000")),
                eq(com.example.Notification.Service.model.entity.Notification.NotificationType.TRANSACTION_COMPLETED),
                messageCaptor.capture()
        );
        assertThat(messageCaptor.getValue()).contains("456").contains("100.50").contains("TRANSFER");
    }

    @Test
    void consumeUserCreated_handlesInvalidJsonGracefully() {
        consumer.consumeUserCreated("invalid-json");
        verify(notificationService, never()).createNotification(any(), any(), any());
    }
}
