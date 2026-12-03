package com.expresspay.order.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AttemptResponse(
        Long transactionId,
        String transactionUuid,
        String status,
        String paymentMethodType,
        String paymentMethod,
        BigDecimal amount,
        String failureCode,
        String failureMessage,
        String cardLast4,
        String cardBrand,
        Instant createdAt
) {
}
