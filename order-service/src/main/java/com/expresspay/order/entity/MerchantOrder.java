package com.expresspay.order.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.Map;

@Entity
@Table(name = "merchant_orders")
public class MerchantOrder extends BaseEntity {

    @Column(name = "order_id", nullable = false, length = 100)
    private String orderId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_account_id", nullable = false)
    private MerchantAccount merchantAccount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 30)
    private String status = OrderStatus.NEW;

    @Column(name = "payment_method_type", length = 30)
    private String paymentMethodType;

    @Column(name = "payment_method", length = 30)
    private String paymentMethod;

    @Column(name = "return_url", nullable = false, length = 1000)
    private String returnUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> metadata;

    @Version
    private long version;

    protected MerchantOrder() {
    }

    public MerchantOrder(String orderId, MerchantAccount merchantAccount, BigDecimal amount,
                         String currency, String returnUrl, Map<String, Object> metadata) {
        this.orderId = orderId;
        this.merchantAccount = merchantAccount;
        this.amount = amount;
        this.currency = currency;
        this.returnUrl = returnUrl;
        this.metadata = metadata;
    }

    public String getOrderId() {
        return orderId;
    }

    public MerchantAccount getMerchantAccount() {
        return merchantAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStatus() {
        return status;
    }

    public String getPaymentMethodType() {
        return paymentMethodType;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getReturnUrl() {
        return returnUrl;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }
}
