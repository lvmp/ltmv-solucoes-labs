package com.ltmv.shipping;

import com.ltmv.shipping.strategy.ShippingStrategy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(ShippingCalculatorTest.PartnerExtensionConfig.class)
class ShippingCalculatorTest {

    @Autowired
    private ShippingCalculatorService calculator;

    @Autowired
    private Map<String, ShippingStrategy> registeredStrategies;

    @TestConfiguration
    static class PartnerExtensionConfig {
        @Bean("PARTNER_BIKE")
        ShippingStrategy partnerBikeStrategy() {
            return ctx -> BigDecimal.valueOf(7.00).add(BigDecimal.valueOf(ctx.distanceKm() * 1.00));
        }
    }

    @Test
    void shouldApplyBlackFridayCouponWithoutCorruptingStandardFreight() {
        ShippingContext ctx = new ShippingContext(
                "STANDARD", 2.0, 100, "SUDESTE", false, false, "BLACKFRIDAY", BigDecimal.valueOf(150.00)
        );
        ShippingQuote quote = calculator.calculate(ctx);
        System.out.printf("[EP05-SOLUCAO] STANDARD+BLACKFRIDAY | Frete=%s | Desconto=%s | Final=%s%n",
                quote.freightCost(), quote.discount(), quote.finalCost());
        assertThat(quote.freightCost()).isEqualByComparingTo("22.00");
        assertThat(quote.discount()).isEqualByComparingTo("11.00");
        assertThat(quote.finalCost()).isEqualByComparingTo("11.00");
    }

    @Test
    void shouldSupportDroneModalityRequestedBySalesTeam() {
        ShippingContext ctx = new ShippingContext(
                "DRONE", 1.5, 10, "SUDESTE", false, false, null, BigDecimal.valueOf(300.00)
        );
        ShippingQuote quote = calculator.calculate(ctx);
        System.out.printf("[EP05-SOLUCAO] DRONE | Frete=%s | Final=%s%n",
                quote.freightCost(), quote.finalCost());
        assertThat(quote.finalCost()).isEqualByComparingTo("50.00");
    }

    @Test
    void shouldSupportExternalCarrierStrategyWithSpringDi() {
        ShippingContext ctx = new ShippingContext(
                "CARRIER_API", 2.0, 80, "SUDESTE", false, false, null, BigDecimal.valueOf(180.00)
        );
        ShippingQuote quote = calculator.calculate(ctx);
        System.out.printf("[EP05-SOLUCAO] CARRIER_API (Spring DI) | Frete=%s | Final=%s%n",
                quote.freightCost(), quote.finalCost());
        assertThat(quote.finalCost()).isEqualByComparingTo("46.00");
    }

    @Test
    void shouldPlugNewModalityWithoutEditingCalculatorService() {
        ShippingContext ctx = new ShippingContext(
                "PARTNER_BIKE", 2.0, 8, "SUDESTE", false, false, null, BigDecimal.valueOf(120.00)
        );
        ShippingQuote quote = calculator.calculate(ctx);
        System.out.printf("[EP05-SOLUCAO] OCP-PROOF PARTNER_BIKE | Strategies=%d | Final=%s%n",
                registeredStrategies.size(), quote.finalCost());
        assertThat(registeredStrategies).containsKeys(
                "STANDARD", "EXPRESS", "SAME_DAY", "PICKUP_LOCKER", "DRONE", "CARRIER_API", "PARTNER_BIKE"
        );
        assertThat(quote.finalCost()).isEqualByComparingTo("15.00");
    }

    @Test
    void shouldApplyFreeShippingCouponWhenSubtotalMeetsThreshold() {
        ShippingContext ctx = new ShippingContext(
                "EXPRESS", 3.0, 100, "NORDESTE", true, true, "FRETEGRATIS", BigDecimal.valueOf(250.00)
        );
        ShippingQuote quote = calculator.calculate(ctx);
        System.out.printf("[EP05-SOLUCAO] EXPRESS+FRETEGRATIS | Frete=%s | Desconto=%s | Final=%s%n",
                quote.freightCost(), quote.discount(), quote.finalCost());
        assertThat(quote.freightCost()).isEqualByComparingTo("75.00");
        assertThat(quote.finalCost()).isEqualByComparingTo("0.00");
    }

    @Test
    void shouldFailFastOnUnsupportedModality() {
        ShippingContext ctx = new ShippingContext(
                "TELEPORT", 1.0, 5, "SUDESTE", false, false, null, BigDecimal.valueOf(100.00)
        );
        assertThatThrownBy(() -> calculator.calculate(ctx))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("TELEPORT");
    }
}
