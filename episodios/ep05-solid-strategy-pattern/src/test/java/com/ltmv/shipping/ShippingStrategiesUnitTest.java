package com.ltmv.shipping;

import com.ltmv.shipping.client.CarrierRateClient;
import com.ltmv.shipping.discount.DiscountPolicy;
import com.ltmv.shipping.strategy.CarrierApiShippingStrategy;
import com.ltmv.shipping.strategy.DroneShippingStrategy;
import com.ltmv.shipping.strategy.PickupLockerShippingStrategy;
import com.ltmv.shipping.strategy.StandardShippingStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitarios puros (SEM subir Spring Boot) executando em milissegundos:
 * prova pratica do SRP — cada regra pode ser testada em isolamento total.
 */
class ShippingStrategiesUnitTest {

    @Test
    void standardStrategyShouldApplyRegionalAndFragileSurcharges() {
        var strategy = new StandardShippingStrategy();
        var ctx = new ShippingContext("STANDARD", 2.0, 100, "NORDESTE", true, false, null, BigDecimal.valueOf(150));
        // 12 + 5 + 5 + 8 (NORDESTE) + 6 (fragile) = 36.00
        assertThat(strategy.calculate(ctx)).isEqualByComparingTo("36.00");
    }

    @Test
    void droneStrategyShouldRejectPackagesOver3Kg() {
        var strategy = new DroneShippingStrategy();
        var ctx = new ShippingContext("DRONE", 4.0, 5, "SUDESTE", false, false, null, BigDecimal.valueOf(200));
        assertThatThrownBy(() -> strategy.calculate(ctx))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("3kg");
    }

    @Test
    void pickupLockerStrategyShouldCalculateFlatPlusWeight() {
        var strategy = new PickupLockerShippingStrategy();
        var ctx = new ShippingContext("PICKUP_LOCKER", 3.0, 20, "SUDESTE", false, false, null, BigDecimal.valueOf(100));
        assertThat(strategy.calculate(ctx)).isEqualByComparingTo("10.90");
    }

    @Test
    void carrierApiStrategyShouldUseInjectedRateClient() {
        var strategy = new CarrierApiShippingStrategy(new CarrierRateClient());
        var ctx = new ShippingContext("CARRIER_API", 2.0, 80, "SUDESTE", false, false, null, BigDecimal.valueOf(180));
        // 18 + (0.30 * 80) + (2 * 2) = 18 + 24 + 4 = 46.00
        assertThat(strategy.calculate(ctx)).isEqualByComparingTo("46.00");
    }

    @Test
    void discountPolicyShouldCapDiscountToFreightCost() {
        var policy = new DiscountPolicy();
        var ctx = new ShippingContext("STANDARD", 2.0, 100, "SUDESTE", false, true, "FRETEGRATIS", BigDecimal.valueOf(250));
        assertThat(policy.calculateDiscount(ctx, BigDecimal.valueOf(22.00))).isEqualByComparingTo("22.00");
    }
}
