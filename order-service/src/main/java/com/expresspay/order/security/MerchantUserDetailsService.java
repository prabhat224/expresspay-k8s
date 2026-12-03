package com.expresspay.order.security;

import com.expresspay.order.entity.MerchantKey;
import com.expresspay.order.repository.MerchantKeyRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HexFormat;

@Service
public class MerchantUserDetailsService implements UserDetailsService {

    private final MerchantKeyRepository keyRepository;

    public MerchantUserDetailsService(MerchantKeyRepository keyRepository) {
        this.keyRepository = keyRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String keyPrefix) {
        MerchantKey key = keyRepository.findWithMerchantByKeyPrefix(keyPrefix)
                .orElseThrow(() -> new UsernameNotFoundException("Unknown API key"));

        // A revoked key or an inactive merchant is rejected as "disabled".
        boolean enabled = key.isActive() && key.getMerchantAccount().isActive();

        return new MerchantUser(
                key.getKeyPrefix(),
                HexFormat.of().formatHex(key.getKeyHash()),
                key.getMerchantAccount().getId(),
                key.getMerchantAccount().getMerchantId(),
                enabled);
    }
}
