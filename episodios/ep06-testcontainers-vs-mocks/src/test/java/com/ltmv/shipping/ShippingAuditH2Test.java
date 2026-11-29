package com.ltmv.shipping;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("h2")
class ShippingAuditH2Test {

    @Autowired
    private ShippingAuditRepository repository;

    @Test
    void shouldPersistSimpleJpaEntityInH2() {
        repository.save(new ShippingAudit("ORD-001", "STANDARD", new BigDecimal("22.00"), "{\"priority\":\"NORMAL\"}"));
        assertThat(repository.count()).isEqualTo(1);
        System.out.println("[EP06-CAMINHO-A-H2] save() JPA basico passou no H2 em memoria.");
    }

    @Test
    void shouldExecutePostgresJsonbAndOnConflictInH2_FalhaPorDivergenciaDeDialeto() {
        repository.upsertAudit("ORD-100", "DRONE", new BigDecimal("50.00"), "{\"priority\":\"VIP\",\"carrier\":\"LTMV_AIR\"}");
        List<ShippingAudit> vips = repository.findByPriority("VIP");
        assertThat(vips).hasSize(1);
    }
}
