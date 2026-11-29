package com.ltmv.shipping;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShippingAuditServiceMockTest {

    @Mock
    private ShippingAuditRepository repository;

    @InjectMocks
    private ShippingAuditService service;

    @Test
    void shouldRecordAuditUsingMock_FalsoVerdeEmProducao() {
        service.recordAudit("ORD-100", "DRONE", new BigDecimal("50.00"), "vip", "ltmv_air");

        verify(repository).upsertAudit(
            "ORD-100",
            "DRONE",
            new BigDecimal("50.00"),
            "{\"priority\":\"VIP\",\"carrier\":\"LTMV_AIR\"}"
        );
        System.out.println("[EP06-PROBLEMA-MOCK] upsertAudit() VERDE no Mockito — mas o SQL real NUNCA foi executado!");
    }

    @Test
    void shouldListVipShipmentsUsingMock_FalsoVerdeEmProducao() {
        when(repository.findByPriority("VIP")).thenReturn(List.of(
            new ShippingAudit("ORD-100", "DRONE", new BigDecimal("50.00"), "{\"priority\":\"VIP\"}")
        ));

        List<ShippingAudit> result = service.listVipShipments();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOrderCode()).isEqualTo("ORD-100");
        System.out.println("[EP06-PROBLEMA-MOCK] findByPriority('VIP') VERDE no Mockito — operador jsonb ->> nunca validado!");
    }
}
