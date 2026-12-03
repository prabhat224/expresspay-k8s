package com.expresspay.order.repository;

import com.expresspay.order.entity.MerchantOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantOrderRepository extends JpaRepository<MerchantOrder, Long> {

    boolean existsByMerchantAccountIdAndOrderId(Long merchantAccountId, String orderId);

    Optional<MerchantOrder> findByMerchantAccountIdAndOrderId(Long merchantAccountId, String orderId);
}
