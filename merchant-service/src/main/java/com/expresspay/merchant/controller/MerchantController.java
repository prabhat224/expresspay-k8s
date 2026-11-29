package com.expresspay.merchant.controller;

import com.expresspay.merchant.dto.ApiKeyResponse;
import com.expresspay.merchant.dto.CreateMerchantRequest;
import com.expresspay.merchant.dto.CreateMerchantResponse;
import com.expresspay.merchant.dto.MerchantResponse;
import com.expresspay.merchant.dto.UpdateMerchantRequest;
import com.expresspay.merchant.service.MerchantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/merchants")
public class MerchantController {

    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateMerchantResponse onboard(@Valid @RequestBody CreateMerchantRequest request) {
        return merchantService.onboard(request);
    }

    @GetMapping("/{merchantId}")
    public MerchantResponse get(@PathVariable String merchantId) {
        return merchantService.get(merchantId);
    }

    @PatchMapping("/{merchantId}")
    public MerchantResponse update(@PathVariable String merchantId,
                                   @Valid @RequestBody UpdateMerchantRequest request) {
        return merchantService.update(merchantId, request);
    }

    @PostMapping("/{merchantId}/keys")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiKeyResponse createKey(@PathVariable String merchantId) {
        return merchantService.createKey(merchantId);
    }

    @DeleteMapping("/{merchantId}/keys/{keyPrefix}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeKey(@PathVariable String merchantId,
                          @PathVariable String keyPrefix) {
        merchantService.revokeKey(merchantId, keyPrefix);
    }
}
