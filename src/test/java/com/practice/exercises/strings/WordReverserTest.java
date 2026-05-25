package com.practice.exercises.strings;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("WordReverser")
class WordReverserTest {

    WordReverser reverser = new WordReverser();

    @ParameterizedTest(name = "\"{0}\" -> \"{1}\"")
    @CsvSource(value = {
        "'the sky is blue'        | 'blue is sky the'",
        "'hello'                  | 'hello'",
        "''                       | ''",
        "'  hello  world  '       | 'world hello'",
        "'a good   example'       | 'example good a'"
    }, delimiter = '|')
    void reversesWords(String input, String expected) {
        assertThat(reverser.reverseWords(input)).isEqualTo(expected);
    }

    // TODO: add tests for these cases. Pick the ones a senior QE would catch:
    //   - null input              (what should happen? throw or return null?)
    //   - tabs and newlines       (does "internal whitespace" include those?)
    //   - unicode words           ("café over world" -> "world over café")
    //   - very long input         (performance / stack-overflow on recursion)
    //   - single character        (already covered by "a"?)
    //   - all whitespace          ("   " -> ""? or error?)
}
