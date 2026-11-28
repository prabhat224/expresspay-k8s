package com.expresspay.merchant.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "merchant_account")
public class MerchantAccount extends BaseEntity {

    @Column(name = "merchant_id", nullable = false, length = 40)
    private String merchantId;

    @Column(name = "merchant_name", nullable = false, length = 150)
    private String merchantName;

    @Column(name = "webhook_url", length = 500)
    private String webhookUrl;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "encryption_key_id", nullable = false)
    private MerchantEncryptionKey encryptionKey;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;
    protected MerchantAccount() {
    }

    public MerchantAccount(String merchantId, String merchantName, String webhookUrl,
                           MerchantEncryptionKey encryptionKey) {
        this.merchantId = merchantId;
        this.merchantName = merchantName;
        this.webhookUrl = webhookUrl;
        this.encryptionKey = encryptionKey;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public String getWebhookUrl() {
        return webhookUrl;
    }

    public MerchantEncryptionKey getEncryptionKey() {
        return encryptionKey;
    }
    public boolean isActive() {
        return active;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}