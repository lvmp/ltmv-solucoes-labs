package com.ltmv.shipping.strategy;

import com.ltmv.shipping.ShippingContext;

import java.math.BigDecimal;

public interface ShippingStrategy {
    BigDecimal calculate(ShippingContext context);
}
