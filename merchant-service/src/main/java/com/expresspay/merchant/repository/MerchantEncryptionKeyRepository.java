package com.expresspay.merchant.repository;

import com.expresspay.merchant.entity.MerchantEncryptionKey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchantEncryptionKeyRepository extends JpaRepository<MerchantEncryptionKey, Long> {
}