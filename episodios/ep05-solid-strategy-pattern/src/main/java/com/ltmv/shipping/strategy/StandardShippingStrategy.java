package com.ltmv.shipping.strategy;

import com.ltmv.shipping.ShippingContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("STANDARD")
public class StandardShippingStrategy implements ShippingStrategy {

    @Override
    public BigDecimal calculate(ShippingContext ctx) {
        BigDecimal cost = BigDecimal.valueOf(12.00)
                .add(BigDecimal.valueOf(ctx.weightKg() * 2.50))
                .add(BigDecimal.valueOf(ctx.distanceKm() * 0.05));
        if ("NORDESTE".equalsIgnoreCase(ctx.region()) || "NORTE".equalsIgnoreCase(ctx.region())) {
            cost = cost.add(BigDecimal.valueOf(8.00));
        }
        if (ctx.fragile()) {
            cost = cost.add(BigDecimal.valueOf(6.00));
        }
        return cost;
    }
}
