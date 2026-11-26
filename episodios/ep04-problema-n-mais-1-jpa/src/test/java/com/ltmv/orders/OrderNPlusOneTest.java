package com.ltmv.orders;

import com.ltmv.orders.domain.Order;
import com.ltmv.orders.repository.OrderRepository;
import com.ltmv.orders.service.OrderReportService;
import com.ltmv.orders.service.OrderSummaryDto;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OrderNPlusOneTest {

    private static final int TOTAL_ORDERS = 500;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderReportService orderReportService;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Statistics statistics;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();

        List<Order> batch = new ArrayList<>(TOTAL_ORDERS);
        for (int i = 1; i <= TOTAL_ORDERS; i++) {
            Order order = new Order(
                    String.format("ORD-%04d", i),
                    "Cliente " + i,
                    "PAID"
            );
            order.addItem("Plano Cloud LTMV", 1, 15000);
            order.addItem("Suporte 24h", 2, 5000);
            batch.add(order);
        }
        orderRepository.saveAllAndFlush(batch);

        statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
    }

    @Test
    void shouldFetch500OrdersWithoutNPlusOne() {
        long startNs = System.nanoTime();
        List<OrderSummaryDto> summaries = orderReportService.listOrderSummaries();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000;

        long queryCount = statistics.getPrepareStatementCount();
        System.out.printf("[EP04-METRIC] Pedidos=%d | Queries SQL=%d | Tempo=%dms%n",
                summaries.size(), queryCount, elapsedMs);

        assertThat(summaries).hasSize(TOTAL_ORDERS);
        assertThat(summaries.getFirst().itemCount()).isEqualTo(2);
        assertThat(summaries.getFirst().totalCents()).isEqualTo(25000);

        // Guardrail: nao pode disparar N+1 (maximo 2 queries)
        assertThat(queryCount)
                .as("Esperava no maximo 2 queries SQL para 500 pedidos, mas executou %d (N+1!)", queryCount)
                .isLessThanOrEqualTo(2);
    }
}
