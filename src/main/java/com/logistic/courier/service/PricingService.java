package com.logistic.courier.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

/**
 * Central place for shipping-price calculation. Money is always represented
 * with {@link BigDecimal} to avoid floating-point rounding errors.
 */
@Service
public class PricingService {

    private static final BigDecimal LIGHT_PARCEL_PRICE = new BigDecimal("200.00");
    private static final BigDecimal MEDIUM_PARCEL_PRICE = new BigDecimal("400.00");
    private static final BigDecimal HEAVY_PARCEL_PRICE = new BigDecimal("700.00");
    private static final BigDecimal PRICE_PER_KG_OVER_20 = new BigDecimal("50.00");
    private static final BigDecimal FRAGILE_SURCHARGE = new BigDecimal("100.00");

    public BigDecimal calculateShippingCost(int weightInKg, boolean fragile) {
        if (weightInKg <= 0) {
            throw new IllegalArgumentException("Weight must be greater than zero.");
        }

        BigDecimal basePrice;
        if (weightInKg <= 5) {
            basePrice = LIGHT_PARCEL_PRICE;
        } else if (weightInKg <= 10) {
            basePrice = MEDIUM_PARCEL_PRICE;
        } else if (weightInKg <= 20) {
            basePrice = HEAVY_PARCEL_PRICE;
        } else {
            basePrice = BigDecimal.valueOf(weightInKg).multiply(PRICE_PER_KG_OVER_20);
        }

        if (fragile) {
            basePrice = basePrice.add(FRAGILE_SURCHARGE);
        }

        return basePrice.setScale(2, RoundingMode.HALF_UP);
    }
}
