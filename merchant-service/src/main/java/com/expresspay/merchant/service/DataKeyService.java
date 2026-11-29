package com.expresspay.merchant.service;


import com.expresspay.merchant.config.KmsProperties;
import com.expresspay.merchant.entity.MerchantEncryptionKey;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.kms.model.DataKeySpec;

@Service
public class DataKeyService {

    private final KmsClient kmsClient;
    private final KmsProperties properties;

    public DataKeyService(KmsClient kmsClient, KmsProperties properties) {
        this.kmsClient = kmsClient;
        this.properties = properties;
    }

    /**
     * Asks KMS for a new AES-256 data key and returns it in encrypted form only.
     * The result is not saved; the caller saves it.
     */
    public MerchantEncryptionKey newDataKey() {
        var response = kmsClient.generateDataKeyWithoutPlaintext(request -> request
                .keyId(properties.keyId())
                .keySpec(DataKeySpec.AES_256));

        return new MerchantEncryptionKey(
                response.keyId(),
                response.ciphertextBlob().asByteArray());
    }
}