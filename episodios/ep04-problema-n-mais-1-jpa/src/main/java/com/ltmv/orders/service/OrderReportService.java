package com.ltmv.orders.service;

import com.ltmv.orders.domain.Order;
import com.ltmv.orders.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderReportService {

    private final OrderRepository orderRepository;

    public OrderReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryDto> listOrderSummaries() {
        List<Order> orders = orderRepository.findAll(); // 1 query SELECT * FROM orders

        return orders.stream()
                .map(order -> {
                    // Dispara 1 query SELECT * FROM order_items WHERE order_id = ? para CADA pedido (N queries!)
                    long itemCount = order.getItems().size();
                    long totalCents = order.getItems().stream()
                            .mapToLong(item -> item.getUnitPriceCents() * item.getQuantity())
                            .sum();
                    return new OrderSummaryDto(
                            order.getId(),
                            order.getOrderCode(),
                            order.getCustomerName(),
                            itemCount,
                            totalCents
                    );
                })
                .toList();
    }
}
