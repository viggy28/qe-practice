package com.practice.exercises.strings;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import static org.assertj.core.api.Assertions.*;

@DisplayName("BalancedBrackets")
class BalancedBracketsTest {

    BalancedBrackets validator = new BalancedBrackets();

    @Nested
    @DisplayName("Valid inputs")
    class Valid {
        @ParameterizedTest
        @ValueSource(strings = {"", "()", "[]", "{}", "()[]{}", "{[()]}", "(())", "[{()}]"})
        void returnsTrue(String input) {
            assertThat(validator.isBalanced(input)).isTrue();
        }
    }

    @Nested
    @DisplayName("Invalid inputs")
    class Invalid {
        @ParameterizedTest
        @ValueSource(strings = {"(", ")", "(]", "([)]", "{[}]", "((", "))", "{[(])}"})
        void returnsFalse(String input) {
            assertThat(validator.isBalanced(input)).isFalse();
        }
    }

    // TODO: think about — what should happen for strings with non-bracket
    // characters like "a(b)c"? Decide the behavior, write a test, then implement.
    // This kind of clarification is what interviewers want to hear.
}
