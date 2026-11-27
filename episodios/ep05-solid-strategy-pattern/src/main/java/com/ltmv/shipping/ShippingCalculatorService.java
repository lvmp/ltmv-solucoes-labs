package com.ltmv.shipping;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Branch ep05/01-problema:
 * Funcao monolitica com if/else aninhado misturando calculo de frete,
 * taxas regionais, fragilidade e cupons de desconto na mesma variavel mutavel.
 */
@Service
public class ShippingCalculatorService {

    public ShippingQuote calculate(ShippingContext ctx) {
        if (ctx == null || ctx.modality() == null) {
            throw new IllegalArgumentException("Modalidade obrigatoria");
        }

        BigDecimal freight = BigDecimal.ZERO;
        BigDecimal discount = BigDecimal.ZERO;

        if ("STANDARD".equalsIgnoreCase(ctx.modality())) {
            freight = BigDecimal.valueOf(12.00)
                    .add(BigDecimal.valueOf(ctx.weightKg() * 2.50))
                    .add(BigDecimal.valueOf(ctx.distanceKm() * 0.05));
            if ("NORDESTE".equalsIgnoreCase(ctx.region()) || "NORTE".equalsIgnoreCase(ctx.region())) {
                freight = freight.add(BigDecimal.valueOf(8.00));
            }
            if (ctx.fragile()) {
                freight = freight.add(BigDecimal.valueOf(6.00));
            }
        } else if ("EXPRESS".equalsIgnoreCase(ctx.modality())) {
            freight = BigDecimal.valueOf(25.00)
                    .add(BigDecimal.valueOf(ctx.weightKg() * 4.00))
                    .add(BigDecimal.valueOf(ctx.distanceKm() * 0.12));
            if ("NORDESTE".equalsIgnoreCase(ctx.region()) || "NORTE".equalsIgnoreCase(ctx.region())) {
                freight = freight.add(BigDecimal.valueOf(14.00));
            }
            if (ctx.fragile()) {
                freight = freight.add(BigDecimal.valueOf(12.00));
            }
            if (ctx.weightKg() > 15.0) {
                freight = freight.add(BigDecimal.valueOf(20.00));
            }
        } else if ("SAME_DAY".equalsIgnoreCase(ctx.modality())) {
            if (ctx.distanceKm() > 50) {
                throw new IllegalArgumentException("SAME_DAY limitado a 50km");
            }
            freight = BigDecimal.valueOf(45.00)
                    .add(BigDecimal.valueOf(ctx.weightKg() * 6.00))
                    .add(BigDecimal.valueOf(ctx.distanceKm() * 0.40));
            if (ctx.fragile()) {
                freight = freight.add(BigDecimal.valueOf(18.00));
            }
        } else if ("PICKUP_LOCKER".equalsIgnoreCase(ctx.modality())) {
            if (ctx.weightKg() > 10.0) {
                throw new IllegalArgumentException("PICKUP_LOCKER limitado a 10kg");
            }
            freight = BigDecimal.valueOf(7.90)
                    .add(BigDecimal.valueOf(ctx.weightKg() * 1.00));
        } else {
            throw new IllegalArgumentException("Modalidade nao suportada: " + ctx.modality());
        }

        // BUG REAL DE ACOPLAMENTO: ao adicionar regra de cupom dentro do mesmo bloco,
        // um ajuste para BLACKFRIDAY acabou sobrescrevendo o frete de pedidos STANDARD
        // e aplicando desconto VIP em duplicidade.
        if (ctx.couponCode() != null && !ctx.couponCode().isBlank()) {
            if ("BLACKFRIDAY".equalsIgnoreCase(ctx.couponCode())) {
                discount = freight.multiply(BigDecimal.valueOf(0.50));
                if ("STANDARD".equalsIgnoreCase(ctx.modality())) {
                    // Regressao acidental introduzida em alteracao anterior no bloco gigante
                    freight = freight.multiply(BigDecimal.valueOf(1.20));
                }
            } else if ("FRETEGRATIS".equalsIgnoreCase(ctx.couponCode())) {
                if (ctx.orderSubtotal().compareTo(BigDecimal.valueOf(200.00)) >= 0) {
                    discount = freight;
                }
            }
        }

        if (ctx.vipCustomer()) {
            // Soma desconto VIP mesmo quando o cupom ja zerou ou reduziu o frete
            discount = discount.add(freight.multiply(BigDecimal.valueOf(0.15)));
        }

        freight = freight.setScale(2, RoundingMode.HALF_UP);
        discount = discount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal finalCost = freight.subtract(discount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        return new ShippingQuote(ctx.modality().toUpperCase(), freight, discount, finalCost);
    }
}
