package com.ltmv.shipping;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Branch ep05/02-caminho-a (Extract Method apenas):
 * Melhora a legibilidade quebrando em metodos privados e corrige o bug do cupom,
 * POREM mantem o roteador central switch/if-else acoplado na mesma classe (viola OCP e SRP).
 */
@Service
public class ShippingCalculatorService {

    public ShippingQuote calculate(ShippingContext ctx) {
        if (ctx == null || ctx.modality() == null) {
            throw new IllegalArgumentException("Modalidade obrigatoria");
        }

        BigDecimal freight = switch (ctx.modality().toUpperCase()) {
            case "STANDARD" -> calculateStandard(ctx);
            case "EXPRESS" -> calculateExpress(ctx);
            case "SAME_DAY" -> calculateSameDay(ctx);
            case "PICKUP_LOCKER" -> calculatePickupLocker(ctx);
            case "DRONE" -> calculateDrone(ctx);
            default -> throw new IllegalArgumentException("Modalidade nao suportada: " + ctx.modality());
        };

        BigDecimal discount = calculateDiscount(ctx, freight);

        freight = freight.setScale(2, RoundingMode.HALF_UP);
        discount = discount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal finalCost = freight.subtract(discount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        return new ShippingQuote(ctx.modality().toUpperCase(), freight, discount, finalCost);
    }

    private BigDecimal calculateStandard(ShippingContext ctx) {
        BigDecimal cost = BigDecimal.valueOf(12.00)
                .add(BigDecimal.valueOf(ctx.weightKg() * 2.50))
                .add(BigDecimal.valueOf(ctx.distanceKm() * 0.05));
        if (isRemoteRegion(ctx.region())) cost = cost.add(BigDecimal.valueOf(8.00));
        if (ctx.fragile()) cost = cost.add(BigDecimal.valueOf(6.00));
        return cost;
    }

    private BigDecimal calculateExpress(ShippingContext ctx) {
        BigDecimal cost = BigDecimal.valueOf(25.00)
                .add(BigDecimal.valueOf(ctx.weightKg() * 4.00))
                .add(BigDecimal.valueOf(ctx.distanceKm() * 0.12));
        if (isRemoteRegion(ctx.region())) cost = cost.add(BigDecimal.valueOf(14.00));
        if (ctx.fragile()) cost = cost.add(BigDecimal.valueOf(12.00));
        if (ctx.weightKg() > 15.0) cost = cost.add(BigDecimal.valueOf(20.00));
        return cost;
    }

    private BigDecimal calculateSameDay(ShippingContext ctx) {
        if (ctx.distanceKm() > 50) throw new IllegalArgumentException("SAME_DAY limitado a 50km");
        BigDecimal cost = BigDecimal.valueOf(45.00)
                .add(BigDecimal.valueOf(ctx.weightKg() * 6.00))
                .add(BigDecimal.valueOf(ctx.distanceKm() * 0.40));
        if (ctx.fragile()) cost = cost.add(BigDecimal.valueOf(18.00));
        return cost;
    }

    private BigDecimal calculatePickupLocker(ShippingContext ctx) {
        if (ctx.weightKg() > 10.0) throw new IllegalArgumentException("PICKUP_LOCKER limitado a 10kg");
        return BigDecimal.valueOf(7.90).add(BigDecimal.valueOf(ctx.weightKg() * 1.00));
    }

    private BigDecimal calculateDrone(ShippingContext ctx) {
        if (ctx.weightKg() > 3.0 || ctx.distanceKm() > 15) {
            throw new IllegalArgumentException("DRONE limitado a 3kg e 15km");
        }
        return BigDecimal.valueOf(35.00).add(BigDecimal.valueOf(ctx.distanceKm() * 1.50));
    }

    private BigDecimal calculateDiscount(ShippingContext ctx, BigDecimal freight) {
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

    private boolean isRemoteRegion(String region) {
        return "NORDESTE".equalsIgnoreCase(region) || "NORTE".equalsIgnoreCase(region);
    }
}
