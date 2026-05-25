package com.practice.exercises.strings;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("VersionComparator")
class VersionComparatorTest {

    VersionComparator cmp = new VersionComparator();

    @ParameterizedTest(name = "{0} compared to {1} is {2}")
    @CsvSource({
        "1.0,    1.0,     EQUAL",
        "1.10,   1.9,     GREATER",
        "1.9,    1.10,    LESS",
        "1.0,    1,       EQUAL",
        "1.0.0,  1,       EQUAL",
        "2.0,    1.9.9,   GREATER",
        "01.001, 1.1,     EQUAL"
    })
    void compares(String v1, String v2, String expected) {
        int result = cmp.compare(v1, v2);
        switch (expected) {
            case "EQUAL"   -> assertThat(result).isZero();
            case "GREATER" -> assertThat(result).isPositive();
            case "LESS"    -> assertThat(result).isNegative();
        }
    }

    // TODO: add tests for malformed input — what should "1..0" or "abc" do?
}
