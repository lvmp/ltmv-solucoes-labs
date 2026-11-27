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
        System.out.printf("[EP05-PROBLEMA] STANDARD+BLACKFRIDAY | Frete=%s | Desconto=%s | Final=%s%n",
                quote.freightCost(), quote.discount(), quote.finalCost());

        // Esperado: frete base = 12 + (2*2.5) + (100*0.05) = 22.00; desconto 50% = 11.00; final = 11.00
        assertThat(quote.freightCost()).isEqualByComparingTo("22.00");
        assertThat(quote.finalCost()).isEqualByComparingTo("11.00");
    }

    @Test
    void shouldSupportDroneModalityRequestedBySalesTeam() {
        ShippingContext ctx = new ShippingContext(
                "DRONE", 1.5, 10, "SUDESTE", false, false, null, BigDecimal.valueOf(300.00)
        );

        // Falha: exige abrir e editar novamente a cadeia gigante de if/else
        ShippingQuote quote = calculator.calculate(ctx);
        assertThat(quote.finalCost()).isGreaterThan(BigDecimal.ZERO);
    }
}
