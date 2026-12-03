package com.expresspay.order.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

// Read-only view of a table owned by payment-service.
@Entity
@Table(name = "transaction_detail")
public class TransactionDetail {

    @Id
    @Column(name = "transaction_id", insertable = false, updatable = false)
    private Long transactionId;

    @Column(name = "transaction_uuid", insertable = false, updatable = false)
    private String transactionUuid;

    @Column(name = "order_id", insertable = false, updatable = false)
    private String orderId;

    @Column(name = "merchant_account_id", insertable = false, updatable = false)
    private Long merchantAccountId;

    @Column(name = "payment_method_type", insertable = false, updatable = false)
    private String paymentMethodType;

    @Column(name = "payment_method", insertable = false, updatable = false)
    private String paymentMethod;

    @Column(insertable = false, updatable = false)
    private BigDecimal amount;

    @Column(insertable = false, updatable = false)
    private String status;

    @Column(name = "failure_code", insertable = false, updatable = false)
    private String failureCode;

    @Column(name = "failure_message", insertable = false, updatable = false)
    private String failureMessage;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    protected TransactionDetail() {
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public String getTransactionUuid() {
        return transactionUuid;
    }

    public String getPaymentMethodType() {
        return paymentMethodType;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getFailureCode() {
        return failureCode;
    }

    public String getFailureMessage() {
        return failureMessage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
