package com.logistic.courier.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    @Test
    void chargesBasePriceForLightParcel() {
        assertThat(pricingService.calculateShippingCost(3, false))
                .isEqualByComparingTo(new BigDecimal("200.00"));
    }

    @Test
    void chargesMediumPriceForParcelUpToTenKg() {
        assertThat(pricingService.calculateShippingCost(10, false))
                .isEqualByComparingTo(new BigDecimal("400.00"));
    }

    @Test
    void chargesHeavyPriceForParcelUpToTwentyKg() {
        assertThat(pricingService.calculateShippingCost(20, false))
                .isEqualByComparingTo(new BigDecimal("700.00"));
    }

    @Test
    void chargesPerKilogramAboveTwentyKg() {
        assertThat(pricingService.calculateShippingCost(25, false))
                .isEqualByComparingTo(new BigDecimal("1250.00"));
    }

    @Test
    void addsFragileSurcharge() {
        assertThat(pricingService.calculateShippingCost(3, true))
                .isEqualByComparingTo(new BigDecimal("300.00"));
    }

    @Test
    void rejectsNonPositiveWeight() {
        assertThatThrownBy(() -> pricingService.calculateShippingCost(0, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
