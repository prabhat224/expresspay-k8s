package com.expresspay.order.repository;

import com.expresspay.order.entity.TransactionDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionDetailRepository extends JpaRepository<TransactionDetail, Long> {

    List<TransactionDetail> findByMerchantAccountIdAndOrderIdOrderByTransactionIdAsc(
            Long merchantAccountId, String orderId);
}
