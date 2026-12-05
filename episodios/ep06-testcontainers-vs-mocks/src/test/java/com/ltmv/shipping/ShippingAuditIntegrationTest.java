package com.ltmv.shipping;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ShippingAuditIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private ShippingAuditRepository repository;

    @Test
    void shouldUpsertJsonbAndQueryByPriorityOnRealPostgres() {
        repository.upsertAudit("ORD-100", "DRONE", new BigDecimal("50.00"), "{\"priority\":\"VIP\",\"carrier\":\"LTMV_AIR\"}");
        repository.upsertAudit("ORD-101", "STANDARD", new BigDecimal("22.00"), "{\"priority\":\"NORMAL\",\"carrier\":\"LTMV_ROAD\"}");

        List<ShippingAudit> vips = repository.findByPriority("VIP");

        assertThat(vips).hasSize(1);
        assertThat(vips.get(0).getOrderCode()).isEqualTo("ORD-100");
        assertThat(vips.get(0).getAmount()).isEqualByComparingTo("50.00");
        System.out.println("[EP06-TESTCONTAINERS] PostgreSQL 16 REAL validou CAST jsonb + operador ->> com sucesso!");
    }

    @Test
    void shouldUpdateExistingOrderIdempotentlyWithOnConflict() {
        repository.upsertAudit("ORD-200", "EXPRESS", new BigDecimal("35.00"), "{\"priority\":\"NORMAL\",\"carrier\":\"LTMV_ROAD\"}");
        repository.upsertAudit("ORD-200", "DRONE", new BigDecimal("60.00"), "{\"priority\":\"VIP\",\"carrier\":\"LTMV_AIR\"}");

        assertThat(repository.count()).isEqualTo(1);
        List<ShippingAudit> vips = repository.findByPriority("VIP");
        assertThat(vips).hasSize(1);
        assertThat(vips.get(0).getModality()).isEqualTo("DRONE");
        assertThat(vips.get(0).getAmount()).isEqualByComparingTo("60.00");
        System.out.println("[EP06-TESTCONTAINERS] ON CONFLICT (order_code) DO UPDATE validado no Postgres real: 1 registro atualizado!");
    }
}
