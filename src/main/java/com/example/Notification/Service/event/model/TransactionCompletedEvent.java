package com.example.Notification.Service.event.model;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionCompletedEvent {

    private UUID eventId;
    private String eventType;
    private LocalDateTime timestamp;
    private String serviceName;
    private TransactionEventData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionEventData {
        private Long transactionId;
        private Long fromAccount;
        private Long toAccount;
        private BigDecimal amount;
        private String transactionType;
        private LocalDateTime completedAt;
    }
}
