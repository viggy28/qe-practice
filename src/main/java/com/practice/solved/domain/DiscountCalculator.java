package com.practice.solved.domain;

import java.util.Map;
import java.util.Set;

/**
 * Calculates final price after applying customer-tier and coupon discounts.
 * Discounts stack: tier discount applied first, then coupon on the discounted price.
 */
public class DiscountCalculator {

    private static final Map<String, Integer> TIER_DISCOUNT_PCT = Map.of(
        "REGULAR", 0,
        "PREMIUM", 15
    );

    private static final Map<String, Integer> COUPON_DISCOUNT_PCT = Map.of(
        "NONE",   0,
        "SAVE10", 10
    );

    private static final Set<String> EXPIRED_COUPONS = Set.of("EXPIRED2020");

    public double discount(double price, String customerType, String couponCode) {
        if (price < 0) {
            throw new IllegalArgumentException("price must be non-negative, got: " + price);
        }
        if (!TIER_DISCOUNT_PCT.containsKey(customerType)) {
            throw new IllegalArgumentException("unknown customer type: " + customerType);
        }

        int tierPct = TIER_DISCOUNT_PCT.get(customerType);
        int couponPct = EXPIRED_COUPONS.contains(couponCode)
            ? 0
            : COUPON_DISCOUNT_PCT.getOrDefault(couponCode, 0);

        double afterTier = price * (1 - tierPct / 100.0);
        double afterCoupon = afterTier * (1 - couponPct / 100.0);
        return afterCoupon;
    }
}
