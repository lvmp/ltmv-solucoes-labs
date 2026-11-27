package com.ltmv.shipping.strategy;

import com.ltmv.shipping.ShippingContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("PICKUP_LOCKER")
public class PickupLockerShippingStrategy implements ShippingStrategy {

    @Override
    public BigDecimal calculate(ShippingContext ctx) {
        if (ctx.weightKg() > 10.0) {
            throw new IllegalArgumentException("PICKUP_LOCKER limitado a 10kg");
        }
        return BigDecimal.valueOf(7.90)
                .add(BigDecimal.valueOf(ctx.weightKg() * 1.00));
    }
}
