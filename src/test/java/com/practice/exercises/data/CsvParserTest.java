package com.practice.exercises.data;

import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@DisplayName("CsvParser")
class CsvParserTest {

    CsvParser parser = new CsvParser();

    @Test
    void parsesWellFormedRows() {
        List<Map<String, String>> rows = parser.parse(List.of(
            "name, age, email",
            "alice, 30, alice@x.com",
            "bob, 25, bob@x.com"
        ));

        assertThat(rows).hasSize(2);
        assertThat(rows.get(0))
            .containsEntry("name", "alice")
            .containsEntry("age", "30")
            .containsEntry("email", "alice@x.com");
        assertThat(parser.skippedCount()).isZero();
    }

    @Test
    void skipsRowsWithWrongColumnCount() {
        List<Map<String, String>> rows = parser.parse(List.of(
            "name, age, email",
            "alice, 30, alice@x.com",
            "bob, 25",
            "carol, 22, carol@x.com, extra"
        ));

        assertThat(rows).hasSize(1);
        assertThat(parser.skippedCount()).isEqualTo(2);
    }

    @Test
    void allowsEmptyValues() {
        List<Map<String, String>> rows = parser.parse(List.of(
            "name, age, email",
            "carol, , carol@x.com"
        ));

        assertThat(rows.get(0))
            .containsEntry("name", "carol")
            .containsEntry("age", "")
            .containsEntry("email", "carol@x.com");
    }

    // TODO: tests for empty input, header-only, quoted values with commas
}
