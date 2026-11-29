package com.expresspay.merchant.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.kms")
public record KmsProperties(
        String endpoint,
        String region,
        String keyId
) {
}