package com.expresspay.merchant.repository;

import com.expresspay.merchant.entity.MerchantKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantKeyRepository extends JpaRepository<MerchantKey, Long> {

    Optional<MerchantKey> findByKeyPrefixAndMerchantAccountMerchantId(String keyPrefix, String merchantId);
}