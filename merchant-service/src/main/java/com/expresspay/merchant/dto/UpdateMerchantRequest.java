package com.expresspay.merchant.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// A field left out of the request stays unchanged.
public record UpdateMerchantRequest(
        @Size(max = 150) @Pattern(regexp = ".*\\S.*") String merchantName,
        @Size(max = 500) @Pattern(regexp = "^https?://.+") String webhookUrl,
        Boolean active
) {
}