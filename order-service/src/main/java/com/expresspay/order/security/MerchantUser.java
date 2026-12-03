package com.expresspay.order.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// The logged-in merchant. Username is the key prefix; the password is the stored key hash.
public class MerchantUser implements UserDetails {

    private final String keyPrefix;
    private final String keyHashHex;
    private final Long merchantAccountId;
    private final String merchantId;
    private final boolean enabled;

    public MerchantUser(String keyPrefix, String keyHashHex, Long merchantAccountId,
                        String merchantId, boolean enabled) {
        this.keyPrefix = keyPrefix;
        this.keyHashHex = keyHashHex;
        this.merchantAccountId = merchantAccountId;
        this.merchantId = merchantId;
        this.enabled = enabled;
    }

    public Long getMerchantAccountId() {
        return merchantAccountId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return keyHashHex;
    }

    @Override
    public String getUsername() {
        return keyPrefix;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
