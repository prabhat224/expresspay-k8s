package com.expresspay.order.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

// Read-only view of a table owned by merchant-service.
@Entity
@Table(name = "merchant_account")
public class MerchantAccount extends BaseEntity {

    @Column(name = "merchant_id", nullable = false, length = 40, insertable = false, updatable = false)
    private String merchantId;

    @Column(name = "is_active", nullable = false, insertable = false, updatable = false)
    private boolean active;

    protected MerchantAccount() {
    }

    public String getMerchantId() {
        return merchantId;
    }

    public boolean isActive() {
        return active;
    }
}
