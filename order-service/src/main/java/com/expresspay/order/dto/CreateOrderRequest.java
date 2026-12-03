package com.expresspay.order.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Map;

public record CreateOrderRequest(
        @NotBlank @Size(max = 100) @Pattern(regexp = "^[A-Za-z0-9_-]+$") String orderId,
        @NotNull @DecimalMin("0.01") @Digits(integer = 13, fraction = 2) BigDecimal amount,
        @NotBlank @Pattern(regexp = "^[A-Z]{3}$") String currency,
        @NotBlank @Size(max = 1000) @Pattern(regexp = "^https?://.+") String returnUrl,
        Map<String, Object> metadata
) {
}
