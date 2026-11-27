package com.ltmv.shipping.strategy;

import com.ltmv.shipping.ShippingContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("DRONE")
public class DroneShippingStrategy implements ShippingStrategy {

    @Override
    public BigDecimal calculate(ShippingContext ctx) {
        if (ctx.weightKg() > 3.0 || ctx.distanceKm() > 15) {
            throw new IllegalArgumentException("DRONE limitado a 3kg e 15km");
        }
        return BigDecimal.valueOf(35.00)
                .add(BigDecimal.valueOf(ctx.distanceKm() * 1.50));
    }
}
