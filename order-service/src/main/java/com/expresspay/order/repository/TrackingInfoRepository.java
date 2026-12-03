package com.expresspay.order.repository;

import com.expresspay.order.entity.TrackingInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface TrackingInfoRepository extends JpaRepository<TrackingInfo, Long> {

    List<TrackingInfo> findByTransactionIdIn(Collection<Long> transactionIds);
}
