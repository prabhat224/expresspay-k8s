package com.expresspay.order.repository;

import com.expresspay.order.entity.MerchantAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchantAccountRepository extends JpaRepository<MerchantAccount, Long> {
}
