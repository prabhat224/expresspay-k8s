package com.expresspay.order.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// Read-only view of a table owned by merchant-service.
@Entity
@Table(name = "merchant_keys")
public class MerchantKey extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_account_id", nullable = false, insertable = false, updatable = false)
    private MerchantAccount merchantAccount;

    @Column(name = "key_prefix", nullable = false, length = 20, insertable = false, updatable = false)
    private String keyPrefix;

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "key_hash", nullable = false, length = 32, insertable = false, updatable = false)
    private byte[] keyHash;

    @Column(name = "is_active", nullable = false, insertable = false, updatable = false)
    private boolean active;

    protected MerchantKey() {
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
}
