package com.expresspay.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderStatusResponse(
        String orderId,
        String status,
        BigDecimal amount,
        String currency,
        String paymentMethodType,
        String paymentMethod,
        Instant createdAt,
        Instant updatedAt,
        List<AttemptResponse> attempts
) {
}
