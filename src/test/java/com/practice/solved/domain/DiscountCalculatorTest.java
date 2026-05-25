package com.practice.solved.domain;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import static org.assertj.core.api.Assertions.*;

@DisplayName("DiscountCalculator")
class DiscountCalculatorTest {

    DiscountCalculator calc = new DiscountCalculator();

    @Nested
    @DisplayName("Happy path")
    class HappyPath {
        @ParameterizedTest(name = "{0} + {1} on ${2} = ${3}")
        @CsvSource({
            "REGULAR, NONE,    100.00, 100.00",
            "REGULAR, SAVE10,  100.00,  90.00",
            "PREMIUM, NONE,    100.00,  85.00",
            "PREMIUM, SAVE10,  100.00,  76.50"  // 15% then 10% = 0.85 * 0.90
        })
        void appliesCorrectDiscount(String type, String coupon, double price, double expected) {
            assertThat(calc.discount(price, type, coupon))
                .isEqualTo(expected, within(0.001));
        }
    }

    @Nested
    @DisplayName("Boundaries")
    class Boundaries {
        @Test
        void zeroPriceReturnsZero() {
            assertThat(calc.discount(0.00, "PREMIUM", "SAVE10")).isZero();
        }

        @Test
        void veryLargePriceDoesNotOverflow() {
            // 1M * 0.85 * 0.90 = 765,000
            assertThat(calc.discount(1_000_000.00, "PREMIUM", "SAVE10"))
                .isEqualTo(765_000.00, within(0.01));
        }
    }

    @Nested
    @DisplayName("Invalid input")
    class Invalid {
        @ParameterizedTest
        @ValueSource(doubles = {-0.01, -100.0})
        void negativePriceThrows(double price) {
            assertThatThrownBy(() -> calc.discount(price, "REGULAR", "NONE"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("price");
        }

        @Test
        void unknownCustomerTypeThrows() {
            assertThatThrownBy(() -> calc.discount(100, "VIP", "NONE"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("VIP");
        }

        @Test
        void expiredCouponIsIgnored() {
            // expired coupon treated as no coupon, but customer tier still applies
            assertThat(calc.discount(100, "REGULAR", "EXPIRED2020"))
                .isEqualTo(100.00);
        }
    }
}
