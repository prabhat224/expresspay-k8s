package com.expresspay.merchant.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "merchant_keys")
public class MerchantKey extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_account_id", nullable = false)
    private MerchantAccount merchantAccount;

    @Column(name = "key_prefix", nullable = false, length = 20)
    private String keyPrefix;

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "key_hash", nullable = false, length = 32)
    private byte[] keyHash;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected MerchantKey() {
    }

    public MerchantKey(MerchantAccount merchantAccount, String keyPrefix, byte[] keyHash) {
        this.merchantAccount = merchantAccount;
        this.keyPrefix = keyPrefix;
        this.keyHash = keyHash;
    }

    public MerchantAccount getMerchantAccount() {
        return merchantAccount;
    }
    public String getKeyPrefix() {
        return keyPrefix;
    }

    public byte[] getKeyHash() {
        return keyHash;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }
}