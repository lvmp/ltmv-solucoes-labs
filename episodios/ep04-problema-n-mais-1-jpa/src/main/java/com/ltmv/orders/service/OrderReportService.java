package com.ltmv.orders.service;

import com.ltmv.orders.domain.Order;
import com.ltmv.orders.repository.OrderRepository;
import org.springframework.data.domain.Pageable;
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
        return orderRepository.findOrderSummariesDto();
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryDto> listOrderSummariesViaEntityGraph() {
        List<Order> orders = orderRepository.findAllWithItems();
        return orders.stream().map(this::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryDto> listOrderSummariesPaginated(Pageable pageable) {
        List<Long> pageIds = orderRepository.findOrderIds(pageable);
        if (pageIds.isEmpty()) {
            return List.of();
        }
        return orderRepository.findAllByIdInWithItems(pageIds).stream()
                .map(this::toSummary)
                .toList();
    }

    private OrderSummaryDto toSummary(Order order) {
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
    }
}
