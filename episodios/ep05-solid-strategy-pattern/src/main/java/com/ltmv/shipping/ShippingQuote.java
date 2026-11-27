package com.ltmv.shipping;

import java.math.BigDecimal;

public record ShippingQuote(
        String modality,
        BigDecimal freightCost,
        BigDecimal discount,
        BigDecimal finalCost
) {}
