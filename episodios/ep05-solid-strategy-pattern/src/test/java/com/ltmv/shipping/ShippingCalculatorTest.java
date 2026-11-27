package com.ltmv.shipping;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ShippingCalculatorTest {

    @Autowired
    private ShippingCalculatorService calculator;

    @Test
    void shouldApplyBlackFridayCouponWithoutCorruptingStandardFreight() {
        ShippingContext ctx = new ShippingContext(
                "STANDARD", 2.0, 100, "SUDESTE", false, false, "BLACKFRIDAY", BigDecimal.valueOf(150.00)
        );

        ShippingQuote quote = calculator.calculate(ctx);
        System.out.printf("[EP05-CAMINHO-A] STANDARD+BLACKFRIDAY | Frete=%s | Desconto=%s | Final=%s%n",
                quote.freightCost(), quote.discount(), quote.finalCost());

        assertThat(quote.freightCost()).isEqualByComparingTo("22.00");
        assertThat(quote.finalCost()).isEqualByComparingTo("11.00");
    }

    @Test
    void shouldSupportDroneModalityRequestedBySalesTeam() {
        ShippingContext ctx = new ShippingContext(
                "DRONE", 1.5, 10, "SUDESTE", false, false, null, BigDecimal.valueOf(300.00)
        );

        ShippingQuote quote = calculator.calculate(ctx);
        System.out.printf("[EP05-CAMINHO-A] DRONE | Frete=%s | Final=%s%n",
                quote.freightCost(), quote.finalCost());
        assertThat(quote.finalCost()).isEqualByComparingTo("50.00");
    }

    @Test
    void shouldPlugNewModalityWithoutEditingCalculatorService() {
        // Trade-off visivel do Caminho A: mesmo extraindo metodos privados,
        // toda nova regra do comercial (ex.: PARTNER_BIKE) ainda obriga editar
        // ShippingCalculatorService (violando Open-Closed Principle).
        ShippingContext ctx = new ShippingContext(
                "PARTNER_BIKE", 2.0, 8, "SUDESTE", false, false, null, BigDecimal.valueOf(120.00)
        );

        ShippingQuote quote = calculator.calculate(ctx);
        assertThat(quote.finalCost()).isEqualByComparingTo("15.00");
    }
}
