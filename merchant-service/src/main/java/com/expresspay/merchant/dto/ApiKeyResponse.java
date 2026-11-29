package com.expresspay.merchant.dto;

// The secret is returned only once, when the key is created.
public record ApiKeyResponse(
        String keyPrefix,
        String secret
) {
}