package com.expresspay.merchant.service;

import com.expresspay.merchant.dto.ApiKeyResponse;
import com.expresspay.merchant.dto.CreateMerchantRequest;
import com.expresspay.merchant.dto.CreateMerchantResponse;
import com.expresspay.merchant.dto.MerchantResponse;
import com.expresspay.merchant.dto.UpdateMerchantRequest;
import com.expresspay.merchant.entity.MerchantAccount;
import com.expresspay.merchant.entity.MerchantEncryptionKey;
import com.expresspay.merchant.entity.MerchantKey;
import com.expresspay.merchant.repository.MerchantAccountRepository;
import com.expresspay.merchant.repository.MerchantEncryptionKeyRepository;
import com.expresspay.merchant.repository.MerchantKeyRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MerchantService {

    private final MerchantAccountRepository accountRepository;
    private final MerchantEncryptionKeyRepository encryptionKeyRepository;
    private final MerchantKeyRepository keyRepository;
    private final DataKeyService dataKeyService;
    private final ApiKeyService apiKeyService;
    private final TransactionTemplate transactionTemplate;

    public MerchantService(MerchantAccountRepository accountRepository,
                           MerchantEncryptionKeyRepository encryptionKeyRepository,
                           MerchantKeyRepository keyRepository,
                           DataKeyService dataKeyService,
                           ApiKeyService apiKeyService,
                           TransactionTemplate transactionTemplate) {
        this.accountRepository = accountRepository;
        this.encryptionKeyRepository = encryptionKeyRepository;
        this.keyRepository = keyRepository;
        this.dataKeyService = dataKeyService;
        this.apiKeyService = apiKeyService;
        this.transactionTemplate = transactionTemplate;
    }

    public CreateMerchantResponse onboard(CreateMerchantRequest request) {
        // Reject a duplicate before asking KMS for a key.
        if (accountRepository.existsByMerchantId(request.merchantId())) {
            throw alreadyExists();
        }

        // Call KMS first, so no database connection is held while waiting for it.
        MerchantEncryptionKey dataKey = dataKeyService.newDataKey();

        try {
            return transactionTemplate.execute(status -> save(request, dataKey));
        } catch (DataIntegrityViolationException exception) {
            // Another request may have created the same merchant after our check.
            if (accountRepository.existsByMerchantId(request.merchantId())) {
                throw alreadyExists();
            }
            throw exception;
        }
    }

    // Runs inside one transaction: all three rows are saved, or none of them.
    private CreateMerchantResponse save(CreateMerchantRequest request,
                                        MerchantEncryptionKey dataKey) {
        encryptionKeyRepository.save(dataKey);

        MerchantAccount merchant = accountRepository.save(new MerchantAccount(
                request.merchantId(),
                request.merchantName(),
                request.webhookUrl(),
                dataKey));

        ApiKeyResponse apiKey = apiKeyService.issueKey(merchant);

        return new CreateMerchantResponse(MerchantResponse.from(merchant), apiKey);
    }

    @Transactional(readOnly = true)
    public MerchantResponse get(String merchantId) {
        return MerchantResponse.from(findMerchant(merchantId));
    }

    @Transactional
    public MerchantResponse update(String merchantId, UpdateMerchantRequest request) {
        MerchantAccount merchant = findMerchant(merchantId);

        if (request.merchantName() != null) {
            merchant.setMerchantName(request.merchantName());
        }
        if (request.webhookUrl() != null) {
            merchant.setWebhookUrl(request.webhookUrl());
        }
        if (request.active() != null) {
            merchant.setActive(request.active());
        }

        return MerchantResponse.from(merchant);
    }

    @Transactional
    public ApiKeyResponse createKey(String merchantId) {
        return apiKeyService.issueKey(findMerchant(merchantId));
    }

    @Transactional
    public void revokeKey(String merchantId, String keyPrefix) {
        MerchantKey key = keyRepository
                .findByKeyPrefixAndMerchantAccountMerchantId(keyPrefix, merchantId)
                .orElseThrow(() -> notFound("API key not found"));

        key.deactivate();
    }

    private MerchantAccount findMerchant(String merchantId) {
        return accountRepository.findByMerchantId(merchantId)
                .orElseThrow(() -> notFound("Merchant not found"));
    }

    private static ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private static ResponseStatusException alreadyExists() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Merchant already exists");
    }
}
