package com.expresspay.merchant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateMerchantRequest(
        @NotBlank @Size(max = 40) @Pattern(regexp = "^[A-Za-z0-9_-]+$") String merchantId,
        @NotBlank @Size(max = 150) String merchantName,
        @Size(max = 500) @Pattern(regexp = "^https?://.+") String webhookUrl
) {
}
