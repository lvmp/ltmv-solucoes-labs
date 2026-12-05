package com.ltmv.shipping.client;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Simula um client HTTP / tabela externa gerenciado pelo Spring
 * (ex.: RestClient + Redis Cache) que um Enum Java nao conseguiria injetar.
 */
@Component
public class CarrierRateClient {

    public BigDecimal fetchDynamicRatePerKm(String region) {
        if ("NORDESTE".equalsIgnoreCase(region) || "NORTE".equalsIgnoreCase(region)) {
            return BigDecimal.valueOf(0.45);
        }
        return BigDecimal.valueOf(0.30);
    }
}
