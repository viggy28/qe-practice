package com.practice.exercises.strings;

/**
 * EXERCISE 1 — String manipulation
 *
 * <p>Reverse the order of words in a sentence, preserving internal whitespace
 * collapse. Examples:
 *   - "the sky is blue"          -> "blue is sky the"
 *   - "  hello   world  "        -> "world hello"
 *   - ""                         -> ""
 *   - "a"                        -> "a"
 *
 * <p>Try to solve it without {@code split} first, using only char-array
 * iteration. Then write the {@code split}-based version. Then test both
 * against the same test suite by parameterizing on the implementation.
 */
public class WordReverser {

    public String reverseWords(String input) {
        StringBuilder reversed = new StringBuilder(input.length());
        int end = input.length() - 1;

        while (end >= 0) {
            while (end >= 0 && Character.isWhitespace(input.charAt(end))) {
                end--;
            }

            int start = end;
            while (start >= 0 && !Character.isWhitespace(input.charAt(start))) {
                start--;
            }

            if (start < end) {
                if (reversed.length() > 0) {
                    reversed.append(' ');
                }
                reversed.append(input, start + 1, end + 1);
            }

            end = start - 1;
        }

        return reversed.toString();
    }
}
