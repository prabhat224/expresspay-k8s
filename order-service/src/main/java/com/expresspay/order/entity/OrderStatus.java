package com.expresspay.order.entity;

// Written by payment-service as attempts finish. Kept as text in the database,
// so adding a status needs no table change.
public final class OrderStatus {

    public static final String NEW = "NEW";
    public static final String AUTHORIZED = "AUTHORIZED";
    public static final String CHARGED = "CHARGED";
    public static final String DECLINED = "DECLINED";
    public static final String AUTHENTICATION_FAILED = "AUTHENTICATION_FAILED";
    public static final String AUTHORIZATION_FAILED = "AUTHORIZATION_FAILED";
    public static final String EXPIRED = "EXPIRED";

    private OrderStatus() {
    }
}
