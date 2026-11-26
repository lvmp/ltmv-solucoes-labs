package com.ltmv.orders.repository;

import com.ltmv.orders.domain.Order;
import com.ltmv.orders.service.OrderSummaryDto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Solucao 1: @EntityGraph (1 query com LEFT JOIN trazendo entidades completas)
    @EntityGraph(attributePaths = "items")
    @Query("SELECT o FROM Order o ORDER BY o.id")
    List<Order> findAllWithItems();

    // Solucao 2: DTO Projection (1 query agregada no banco, zero Dirty Checking)
    @Query("""
            SELECT new com.ltmv.orders.service.OrderSummaryDto(
                o.id,
                o.orderCode,
                o.customerName,
                COUNT(i.id),
                COALESCE(SUM(i.unitPriceCents * i.quantity), 0L)
            )
            FROM Order o
            LEFT JOIN o.items i
            GROUP BY o.id, o.orderCode, o.customerName
            ORDER BY o.id
            """)
    List<OrderSummaryDto> findOrderSummariesDto();

    // Solucao 3 (Paginacao segura em 2 queries, sem HHH90003004 em memoria)
    @Query("SELECT o.id FROM Order o ORDER BY o.id")
    List<Long> findOrderIds(Pageable pageable);

    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id IN :ids ORDER BY o.id")
    List<Order> findAllByIdInWithItems(@Param("ids") List<Long> ids);
}
