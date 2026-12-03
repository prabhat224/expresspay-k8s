package com.expresspay.order.repository;

import com.expresspay.order.entity.MerchantKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MerchantKeyRepository extends JpaRepository<MerchantKey, Long> {

    // Loads the merchant in the same query, so no second query is needed.
    @Query("select k from MerchantKey k join fetch k.merchantAccount where k.keyPrefix = :keyPrefix")
    Optional<MerchantKey> findWithMerchantByKeyPrefix(String keyPrefix);
}
