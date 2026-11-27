package com.ltmv.shipping;

import com.ltmv.shipping.discount.DiscountPolicy;
import com.ltmv.shipping.strategy.ShippingStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Optional;

/**
 * Branch ep05/03-solucao-final:
 * Contexto enxuto aplicando SRP, OCP e DIP via Strategy Pattern
 * com injecao automatica de Map<String, ShippingStrategy> pelo Spring Boot.
 */
@Service
public class ShippingCalculatorService {

    private final Map<String, ShippingStrategy> strategies;
    private final DiscountPolicy discountPolicy;

    public ShippingCalculatorService(
            Map<String, ShippingStrategy> strategies,
            DiscountPolicy discountPolicy) {
        this.strategies = strategies;
        this.discountPolicy = discountPolicy;
    }

    public ShippingQuote calculate(ShippingContext ctx) {
        if (ctx == null || ctx.modality() == null) {
            throw new IllegalArgumentException("Modalidade obrigatoria");
        }

        String key = ctx.modality().toUpperCase();
        ShippingStrategy strategy = Optional.ofNullable(strategies.get(key))
                .orElseThrow(() -> new IllegalArgumentException("Modalidade nao suportada: " + key));

        BigDecimal freight = strategy.calculate(ctx).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = discountPolicy.calculateDiscount(ctx, freight).setScale(2, RoundingMode.HALF_UP);
        BigDecimal finalCost = freight.subtract(discount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        return new ShippingQuote(key, freight, discount, finalCost);
    }
}
