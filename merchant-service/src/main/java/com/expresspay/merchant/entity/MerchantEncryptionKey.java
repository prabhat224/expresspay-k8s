package com.expresspay.merchant.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;


@Entity
@Table(name = "merchant_encryption_keys")
public class MerchantEncryptionKey extends BaseEntity {

    @Column(name = "kms_key_id", nullable = false)
    private String kmsKeyId;

    @Column(name = "encrypted_data_key", nullable = false, length = 512)
    private byte[] encryptedDataKey;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected MerchantEncryptionKey() {
    }

    public MerchantEncryptionKey(String kmsKeyId, byte[] encryptedDataKey) {
        this.kmsKeyId = kmsKeyId;
        this.encryptedDataKey = encryptedDataKey;
    }
    public String getKmsKeyId() {
        return kmsKeyId;
    }

    public byte[] getEncryptedDataKey() {
        return encryptedDataKey;
    }

    public boolean isActive() {
        return active;
    }
}