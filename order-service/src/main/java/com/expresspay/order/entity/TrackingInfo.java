package com.expresspay.order.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

// Read-only view of a table owned by payment-service.
@Entity
@Table(name = "tracking_info")
public class TrackingInfo {

    @Id
    @Column(insertable = false, updatable = false)
    private Long id;

    @Column(name = "transaction_id", insertable = false, updatable = false)
    private Long transactionId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(insertable = false, updatable = false)
    private Map<String, Object> metadata;

    protected TrackingInfo() {
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }
}
