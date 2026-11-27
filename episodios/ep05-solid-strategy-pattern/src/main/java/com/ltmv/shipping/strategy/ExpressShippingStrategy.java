package com.ltmv.shipping.strategy;

import com.ltmv.shipping.ShippingContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("EXPRESS")
public class ExpressShippingStrategy implements ShippingStrategy {

    @Override
    public BigDecimal calculate(ShippingContext ctx) {
        BigDecimal cost = BigDecimal.valueOf(25.00)
                .add(BigDecimal.valueOf(ctx.weightKg() * 4.00))
                .add(BigDecimal.valueOf(ctx.distanceKm() * 0.12));
        if ("NORDESTE".equalsIgnoreCase(ctx.region()) || "NORTE".equalsIgnoreCase(ctx.region())) {
            cost = cost.add(BigDecimal.valueOf(14.00));
        }
        if (ctx.fragile()) {
            cost = cost.add(BigDecimal.valueOf(12.00));
        }
        if (ctx.weightKg() > 15.0) {
            cost = cost.add(BigDecimal.valueOf(20.00));
        }
        return cost;
    }
}
