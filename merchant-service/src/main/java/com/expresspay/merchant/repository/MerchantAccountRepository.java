package com.expresspay.merchant.repository;

import com.expresspay.merchant.entity.MerchantAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantAccountRepository extends JpaRepository<MerchantAccount, Long> {

    Optional<MerchantAccount> findByMerchantId(String merchantId);

    boolean existsByMerchantId(String merchantId);
}
