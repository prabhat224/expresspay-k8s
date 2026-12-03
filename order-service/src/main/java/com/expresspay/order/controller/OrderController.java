package com.expresspay.order.controller;

import com.expresspay.order.dto.CreateOrderRequest;
import com.expresspay.order.dto.OrderResponse;
import com.expresspay.order.dto.OrderStatusResponse;
import com.expresspay.order.security.MerchantUser;
import com.expresspay.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@AuthenticationPrincipal MerchantUser merchant,
                                @Valid @RequestBody CreateOrderRequest request) {
        return orderService.create(merchant.getMerchantAccountId(), request);
    }

    @GetMapping("/{orderId}/status")
    public OrderStatusResponse status(@AuthenticationPrincipal MerchantUser merchant,
                                      @PathVariable String orderId) {
        return orderService.getStatus(merchant.getMerchantAccountId(), orderId);
    }
}
