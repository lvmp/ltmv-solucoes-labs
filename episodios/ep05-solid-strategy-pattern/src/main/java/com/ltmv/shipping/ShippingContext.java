package com.ltmv.shipping;

import java.math.BigDecimal;

public record ShippingContext(
        String modality,
        double weightKg,
        int distanceKm,
        String region,
        boolean fragile,
        boolean vipCustomer,
        String couponCode,
        BigDecimal orderSubtotal
) {}
