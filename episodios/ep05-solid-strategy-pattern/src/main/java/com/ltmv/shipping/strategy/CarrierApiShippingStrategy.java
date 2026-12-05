package com.ltmv.shipping.strategy;

import com.ltmv.shipping.ShippingContext;
import com.ltmv.shipping.client.CarrierRateClient;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Prova de DI real dentro de uma Strategy:
 * Somente esta estrategia depende de CarrierRateClient — o ShippingCalculatorService
 * nem sabe que esse client existe!
 */
@Component("CARRIER_API")
public class CarrierApiShippingStrategy implements ShippingStrategy {

    private final CarrierRateClient rateClient;

    public CarrierApiShippingStrategy(CarrierRateClient rateClient) {
        this.rateClient = rateClient;
    }

    @Override
    public BigDecimal calculate(ShippingContext ctx) {
        BigDecimal perKm = rateClient.fetchDynamicRatePerKm(ctx.region());
        return BigDecimal.valueOf(18.00)
                .add(perKm.multiply(BigDecimal.valueOf(ctx.distanceKm())))
                .add(BigDecimal.valueOf(ctx.weightKg() * 2.00));
    }
}
