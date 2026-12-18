package com.orderly.app.order.api;

import com.orderly.app.order.domain.Order;

import java.util.UUID;

public record OrderResponse(UUID id, String status, MoneyResponse total) {
    static OrderResponse from(Order order) {
        return new OrderResponse(order.getOrderId(), order.getStatus().name(), MoneyResponse.from(order.total()));
    }
}
