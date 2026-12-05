package com.ltmv.shipping;

import java.math.BigDecimal;

/**
 * Branch ep05/03-caminho-b-enum (Enum Polimorfico em Java):
 * Elimina o switch central para formulas matematicas puras,
 * POREM nao e um bean gerenciado pelo Spring (nao injeta RestClient/Repository)
 * e ainda exige editar este Enum para qualquer modalidade nova (viola OCP).
 */
public enum ShippingMode {

    STANDARD {
        @Override
        public BigDecimal calculate(ShippingContext ctx) {
            BigDecimal cost = BigDecimal.valueOf(12.00)
                    .add(BigDecimal.valueOf(ctx.weightKg() * 2.50))
                    .add(BigDecimal.valueOf(ctx.distanceKm() * 0.05));
            if (isRemoteRegion(ctx.region())) cost = cost.add(BigDecimal.valueOf(8.00));
            if (ctx.fragile()) cost = cost.add(BigDecimal.valueOf(6.00));
            return cost;
        }
    },
    EXPRESS {
        @Override
        public BigDecimal calculate(ShippingContext ctx) {
            BigDecimal cost = BigDecimal.valueOf(25.00)
                    .add(BigDecimal.valueOf(ctx.weightKg() * 4.00))
                    .add(BigDecimal.valueOf(ctx.distanceKm() * 0.12));
            if (isRemoteRegion(ctx.region())) cost = cost.add(BigDecimal.valueOf(14.00));
            if (ctx.fragile()) cost = cost.add(BigDecimal.valueOf(12.00));
            if (ctx.weightKg() > 15.0) cost = cost.add(BigDecimal.valueOf(20.00));
            return cost;
        }
    },
    SAME_DAY {
        @Override
        public BigDecimal calculate(ShippingContext ctx) {
            if (ctx.distanceKm() > 50) throw new IllegalArgumentException("SAME_DAY limitado a 50km");
            BigDecimal cost = BigDecimal.valueOf(45.00)
                    .add(BigDecimal.valueOf(ctx.weightKg() * 6.00))
                    .add(BigDecimal.valueOf(ctx.distanceKm() * 0.40));
            if (ctx.fragile()) cost = cost.add(BigDecimal.valueOf(18.00));
            return cost;
        }
    },
    PICKUP_LOCKER {
        @Override
        public BigDecimal calculate(ShippingContext ctx) {
            if (ctx.weightKg() > 10.0) throw new IllegalArgumentException("PICKUP_LOCKER limitado a 10kg");
            return BigDecimal.valueOf(7.90).add(BigDecimal.valueOf(ctx.weightKg() * 1.00));
        }
    },
    DRONE {
        @Override
        public BigDecimal calculate(ShippingContext ctx) {
            if (ctx.weightKg() > 3.0 || ctx.distanceKm() > 15) {
                throw new IllegalArgumentException("DRONE limitado a 3kg e 15km");
            }
            return BigDecimal.valueOf(35.00).add(BigDecimal.valueOf(ctx.distanceKm() * 1.50));
        }
    };

    public abstract BigDecimal calculate(ShippingContext ctx);

    private static boolean isRemoteRegion(String region) {
        return "NORDESTE".equalsIgnoreCase(region) || "NORTE".equalsIgnoreCase(region);
    }
}
