package com.expresspay.merchant.service;

import com.expresspay.merchant.dto.ApiKeyResponse;
import com.expresspay.merchant.entity.MerchantAccount;
import com.expresspay.merchant.entity.MerchantKey;
import com.expresspay.merchant.repository.MerchantKeyRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class ApiKeyService {

    private final SecureRandom random = new SecureRandom();
    private final MerchantKeyRepository keyRepository;

    public ApiKeyService(MerchantKeyRepository keyRepository) {
        this.keyRepository = keyRepository;
    }

    public ApiKeyResponse issueKey(MerchantAccount merchant) {
        String keyPrefix = "ep_" + HexFormat.of().formatHex(randomBytes(8));
        String secret = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(randomBytes(32));

        keyRepository.save(new MerchantKey(merchant, keyPrefix, sha256(secret)));

        return new ApiKeyResponse(keyPrefix, secret);
    }

    private byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        random.nextBytes(bytes);
        return bytes;
    }

    private byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
