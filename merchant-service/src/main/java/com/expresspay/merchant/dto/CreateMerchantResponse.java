package com.expresspay.merchant.dto;

public record CreateMerchantResponse(
        MerchantResponse merchant,
        ApiKeyResponse apiKey
) {
}