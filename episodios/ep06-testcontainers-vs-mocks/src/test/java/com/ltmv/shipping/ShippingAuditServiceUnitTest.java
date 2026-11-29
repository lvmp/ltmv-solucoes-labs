package com.ltmv.shipping;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShippingAuditServiceUnitTest {

    private final ShippingAuditService service = new ShippingAuditService(null);

    @Test
    void shouldNormalizePriorityAndCarrierMetadataJson() {
        String json = service.buildMetadataJson("  vip ", " ltmv_air ");
        assertThat(json).isEqualTo("{\"priority\":\"VIP\",\"carrier\":\"LTMV_AIR\"}");
        System.out.println("[EP06-UNITARIO] buildMetadataJson() normalizou VIP + LTMV_AIR em milissegundos (sem banco).");
    }

    @Test
    void shouldRejectNegativeShippingAmount() {
        assertThatThrownBy(() ->
            service.recordAudit("ORD-ERR", "STANDARD", new BigDecimal("-10.00"), "NORMAL", "LTMV")
        )
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("negativo");
        System.out.println("[EP06-UNITARIO] Regra de dominio bloqueou frete negativo sem precisar de Spring ou Docker.");
    }
}
