package com.expresspay.order.service;

import com.expresspay.order.dto.AttemptResponse;
import com.expresspay.order.dto.CreateOrderRequest;
import com.expresspay.order.dto.OrderResponse;
import com.expresspay.order.dto.OrderStatusResponse;
import com.expresspay.order.entity.MerchantAccount;
import com.expresspay.order.entity.MerchantOrder;
import com.expresspay.order.entity.TrackingInfo;
import com.expresspay.order.entity.TransactionDetail;
import com.expresspay.order.repository.MerchantAccountRepository;
import com.expresspay.order.repository.MerchantOrderRepository;
import com.expresspay.order.repository.TrackingInfoRepository;
import com.expresspay.order.repository.TransactionDetailRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final MerchantOrderRepository orderRepository;
    private final MerchantAccountRepository accountRepository;
    private final TransactionDetailRepository transactionRepository;
    private final TrackingInfoRepository trackingRepository;

    public OrderService(MerchantOrderRepository orderRepository,
                        MerchantAccountRepository accountRepository,
                        TransactionDetailRepository transactionRepository,
                        TrackingInfoRepository trackingRepository) {
        this.orderRepository = orderRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.trackingRepository = trackingRepository;
    }

    public OrderResponse create(Long merchantAccountId, CreateOrderRequest request) {
        if (orderRepository.existsByMerchantAccountIdAndOrderId(merchantAccountId, request.orderId())) {
            throw alreadyExists();
        }

        // A reference to the merchant row, without loading it.
        MerchantAccount merchant = accountRepository.getReferenceById(merchantAccountId);

        MerchantOrder order = new MerchantOrder(
                request.orderId(),
                merchant,
                request.amount(),
                request.currency(),
                request.returnUrl(),
                request.metadata());

        try {
            return OrderResponse.from(orderRepository.saveAndFlush(order));
        } catch (DataIntegrityViolationException exception) {
            // Another request created the same order after our check.
            if (orderRepository.existsByMerchantAccountIdAndOrderId(merchantAccountId, request.orderId())) {
                throw alreadyExists();
            }
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public OrderStatusResponse getStatus(Long merchantAccountId, String orderId) {
        MerchantOrder order = orderRepository
                .findByMerchantAccountIdAndOrderId(merchantAccountId, orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        List<TransactionDetail> transactions = transactionRepository
                .findByMerchantAccountIdAndOrderIdOrderByTransactionIdAsc(merchantAccountId, orderId);

        Map<Long, Map<String, Object>> trackingByTransaction = transactions.isEmpty()
                ? Map.of()
                : trackingRepository.findByTransactionIdIn(
                                transactions.stream().map(TransactionDetail::getTransactionId).toList())
                        .stream()
                        .filter(info -> info.getMetadata() != null)
                        .collect(Collectors.toMap(TrackingInfo::getTransactionId, TrackingInfo::getMetadata));

        List<AttemptResponse> attempts = transactions.stream()
                .map(t -> toAttempt(t, trackingByTransaction.getOrDefault(t.getTransactionId(), Map.of())))
                .toList();

        return new OrderStatusResponse(
                order.getOrderId(),
                order.getStatus(),
                order.getAmount(),
                order.getCurrency(),
                order.getPaymentMethodType(),
                order.getPaymentMethod(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                attempts);
    }

    private static AttemptResponse toAttempt(TransactionDetail t, Map<String, Object> tracking) {
        return new AttemptResponse(
                t.getTransactionId(),
                t.getTransactionUuid(),
                t.getStatus(),
                t.getPaymentMethodType(),
                t.getPaymentMethod(),
                t.getAmount(),
                t.getFailureCode(),
                t.getFailureMessage(),
                text(tracking.get("cardLast4")),
                text(tracking.get("cardBrand")),
                t.getCreatedAt());
    }

    private static String text(Object value) {
        return value == null ? null : value.toString();
    }

    private static ResponseStatusException alreadyExists() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Order already exists");
    }
}
