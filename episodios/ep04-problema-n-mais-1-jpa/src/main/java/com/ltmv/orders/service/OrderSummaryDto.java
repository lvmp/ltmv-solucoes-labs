package com.ltmv.orders.service;

public record OrderSummaryDto(
        Long orderId,
        String orderCode,
        String customerName,
        long itemCount,
        long totalCents
) {
}
