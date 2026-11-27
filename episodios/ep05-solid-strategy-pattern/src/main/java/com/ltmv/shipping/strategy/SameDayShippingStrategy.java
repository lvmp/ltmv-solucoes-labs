package com.ltmv.shipping.strategy;

import com.ltmv.shipping.ShippingContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("SAME_DAY")
public class SameDayShippingStrategy implements ShippingStrategy {

    @Override
    public BigDecimal calculate(ShippingContext ctx) {
        if (ctx.distanceKm() > 50) {
            throw new IllegalArgumentException("SAME_DAY limitado a 50km");
        }
        BigDecimal cost = BigDecimal.valueOf(45.00)
                .add(BigDecimal.valueOf(ctx.weightKg() * 6.00))
                .add(BigDecimal.valueOf(ctx.distanceKm() * 0.40));
        if (ctx.fragile()) {
            cost = cost.add(BigDecimal.valueOf(18.00));
        }
        return cost;
    }
}
