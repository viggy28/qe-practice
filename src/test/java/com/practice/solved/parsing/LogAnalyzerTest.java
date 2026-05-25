package com.practice.solved.parsing;

import com.practice.solved.parsing.LogAnalyzer.LogEntry;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@DisplayName("LogAnalyzer")
class LogAnalyzerTest {

    LogAnalyzer analyzer = new LogAnalyzer();

    @Test
    void parsesWellFormedLines() {
        List<LogEntry> entries = analyzer.parse(List.of(
            "2026-01-01T00:00:00 INFO server started",
            "2026-01-01T00:00:01 ERROR connection refused"
        ));

        assertThat(entries).hasSize(2);
        assertThat(entries.get(0).level()).isEqualTo("INFO");
        assertThat(entries.get(1).message()).isEqualTo("connection refused");
        assertThat(analyzer.malformedCount()).isZero();
    }

    @Test
    void skipsMalformedLinesAndCountsThem() {
        List<LogEntry> entries = analyzer.parse(List.of(
            "2026-01-01T00:00:00 INFO ok",
            "garbage line",
            "",
            "2026-01-01T00:00:02 WARN slow query"
        ));

        assertThat(entries).hasSize(2);
        assertThat(analyzer.malformedCount()).isEqualTo(2);
    }

    @Test
    void unknownLogLevelTreatedAsMalformed() {
        List<LogEntry> entries = analyzer.parse(List.of(
            "2026-01-01T00:00:00 FATAL down"  // not in DEBUG|INFO|WARN|ERROR
        ));
        assertThat(entries).isEmpty();
        assertThat(analyzer.malformedCount()).isEqualTo(1);
    }

    @Test
    void topErrorsReturnsByFrequencyDescending() {
        List<LogEntry> entries = analyzer.parse(List.of(
            "t1 ERROR connection refused",
            "t2 ERROR connection refused",
            "t3 ERROR connection refused",
            "t4 ERROR disk full",
            "t5 ERROR disk full",
            "t6 ERROR auth failed",
            "t7 INFO ignore me"
        ));

        List<Map.Entry<String, Long>> top = analyzer.topErrors(entries, 2);

        assertThat(top).hasSize(2);
        assertThat(top.get(0).getKey()).isEqualTo("connection refused");
        assertThat(top.get(0).getValue()).isEqualTo(3L);
        assertThat(top.get(1).getKey()).isEqualTo("disk full");
        assertThat(top.get(1).getValue()).isEqualTo(2L);
    }

    @Test
    void topErrorsHandlesEmptyInput() {
        assertThat(analyzer.topErrors(List.of(), 5)).isEmpty();
    }

    @Test
    void topErrorsRespectsLimitLargerThanData() {
        List<LogEntry> entries = analyzer.parse(List.of(
            "t1 ERROR oops"
        ));
        assertThat(analyzer.topErrors(entries, 10)).hasSize(1);
    }
}
