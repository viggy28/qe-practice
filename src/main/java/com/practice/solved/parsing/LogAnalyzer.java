package com.practice.solved.parsing;

import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

/**
 * Parses simple log lines and aggregates them.
 *
 * <p>Expected format: {@code 2026-01-01T12:00:00 LEVEL message}
 * <p>Lines that don't match are skipped (count tracked via {@link #malformedCount}).
 */
public class LogAnalyzer {

    private static final Pattern LINE = Pattern.compile(
        "^(\\S+)\\s+(DEBUG|INFO|WARN|ERROR)\\s+(.+)$"
    );

    private int malformedCount = 0;

    public record LogEntry(String timestamp, String level, String message) {}

    public List<LogEntry> parse(List<String> lines) {
        malformedCount = 0;
        return lines.stream()
            .map(this::parseLine)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
    }

    private Optional<LogEntry> parseLine(String line) {
        Matcher m = LINE.matcher(line);
        if (!m.matches()) {
            malformedCount++;
            return Optional.empty();
        }
        return Optional.of(new LogEntry(m.group(1), m.group(2), m.group(3)));
    }

    /** Returns the top N messages by frequency among ERROR-level entries. */
    public List<Map.Entry<String, Long>> topErrors(List<LogEntry> entries, int n) {
        return entries.stream()
            .filter(e -> "ERROR".equals(e.level()))
            .collect(Collectors.groupingBy(LogEntry::message, Collectors.counting()))
            .entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(n)
            .toList();
    }

    public int malformedCount() {
        return malformedCount;
    }
}
