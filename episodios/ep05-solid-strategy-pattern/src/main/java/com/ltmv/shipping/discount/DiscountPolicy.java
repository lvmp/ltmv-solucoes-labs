package com.ltmv.shipping.discount;

import com.ltmv.shipping.ShippingContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * SRP (Single Responsibility Principle):
 * Regras de cupom e cliente VIP isoladas do calculo de frete.
 */
@Component
public class DiscountPolicy {

    public BigDecimal calculateDiscount(ShippingContext ctx, BigDecimal freight) {
        if ("FRETEGRATIS".equalsIgnoreCase(ctx.couponCode())
                && ctx.orderSubtotal().compareTo(BigDecimal.valueOf(200.00)) >= 0) {
            return freight;
        }
        BigDecimal discount = BigDecimal.ZERO;
        if ("BLACKFRIDAY".equalsIgnoreCase(ctx.couponCode())) {
            discount = freight.multiply(BigDecimal.valueOf(0.50));
        } else if (ctx.vipCustomer()) {
            discount = freight.multiply(BigDecimal.valueOf(0.15));
        }
        return discount.min(freight);
    }
}
