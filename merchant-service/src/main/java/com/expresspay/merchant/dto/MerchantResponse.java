package com.expresspay.merchant.dto;

import com.expresspay.merchant.entity.MerchantAccount;

import java.time.Instant;

public record MerchantResponse(
        String merchantId,
        String merchantName,
        String webhookUrl,
        boolean active,
        Instant createdAt
) {

    public static MerchantResponse from(MerchantAccount account) {
        return new MerchantResponse(
                account.getMerchantId(),
                account.getMerchantName(),
                account.getWebhookUrl(),
                account.isActive(),
                account.getCreatedAt());
    }
}