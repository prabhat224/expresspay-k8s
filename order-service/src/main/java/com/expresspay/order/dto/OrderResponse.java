package com.expresspay.order.dto;

import com.expresspay.order.entity.MerchantOrder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record OrderResponse(
        String orderId,
        BigDecimal amount,
        String currency,
        String status,
        String returnUrl,
        Map<String, Object> metadata,
        Instant createdAt
) {

    public static OrderResponse from(MerchantOrder order) {
        return new OrderResponse(
                order.getOrderId(),
                order.getAmount(),
                order.getCurrency(),
                order.getStatus(),
                order.getReturnUrl(),
                order.getMetadata(),
                order.getCreatedAt());
    }
}
