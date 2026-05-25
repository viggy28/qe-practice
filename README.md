# QE Coding-Round Practice (Java)

A Maven project for practicing senior QE coding-round questions in Java with
JUnit 5, AssertJ, Mockito, RestAssured, and WireMock.

## Quick start

```bash
# Run all tests (exercises will fail — that's the point)
mvn test

# Run only the solved examples (all should pass)
mvn test -Dtest='com.practice.solved.*'

# Run a specific class
mvn test -Dtest=DiscountCalculatorTest

# Run a specific nested test
mvn test -Dtest='DiscountCalculatorTest$Boundaries'
```

Open in IntelliJ: `File → Open → select the project root → Open as Project`.
IntelliJ will detect Maven and download dependencies automatically.

## Layout

```
src/main/java/com/practice/
├── solved/         <- working code, study these
│   ├── domain/     <- DiscountCalculator, OrderService (Mockito demo)
│   └── parsing/    <- LogAnalyzer
└── exercises/      <- stubbed problems, solve these
    ├── strings/    <- WordReverser, BalancedBrackets, VersionComparator
    ├── data/       <- CsvParser
    └── concurrent/ <- RateLimiter

src/test/java/com/practice/
├── solved/         <- complete test suites — read these for patterns
│   ├── domain/
│   ├── parsing/
│   └── api/        <- RestAssured + WireMock E2E examples
└── exercises/      <- starter tests; you'll add more
```

## Suggested study path

### Day 1: Patterns

1. Read `DiscountCalculatorTest`. Notice `@Nested`, `@ParameterizedTest`,
   `@CsvSource`, AssertJ's `within()` for floats, `assertThatThrownBy()`.
2. Read `OrderServiceTest`. Notice `@Mock` / `@InjectMocks`, stubbing a
   sequence of returns, `verify(...).times(n)`, `ArgumentCaptor`.
3. Run `mvn test -Dtest='com.practice.solved.*'` and watch them pass.

### Day 2: E2E focus

4. Read `JsonPlaceholderApiTest`. Notice the `given/when/then` DSL, Hamcrest
   matchers, JSONPath assertions, scope of E2E assertions (contract, not
   every field).
5. Read `OrderApiWireMockTest`. Notice how WireMock lets you stub error
   responses, slow responses, and verify what your client *sent*. Critical
   skill for E2E tests of code that calls external APIs.

### Day 3+: Exercises

6. Solve `WordReverser`. Make existing tests pass. Then add the TODO cases.
7. Solve `BalancedBrackets`. Classic stack problem.
8. Solve `VersionComparator`. Mind the lexicographic-vs-numeric trap.
9. Solve `CsvParser`. Practice the "track errors, don't throw" pattern.
10. Solve `RateLimiter`. Study the FakeClock — that pattern shows up everywhere.

## What senior QE interviewers watch for

- **Test design**: do you cover equivalence classes, boundaries, invalid input,
  and error paths — without being told?
- **Naming**: are test names sentences? `negativePriceThrows` >>> `testCase1`.
- **No flaky tests**: do you inject `Clock` instead of calling `Instant.now()`?
- **Right level of assertion**: unit tests assert on values, E2E tests assert
  on contract. Don't recheck every field in an E2E test.
- **Mocking discipline**: mock at boundaries (HTTP, DB). Don't mock the thing
  you're testing.
- **Clarifying questions**: "what should happen for null?" beats silently
  picking a behavior. Encode the answer as a test name.

## Common pitfalls

- Forgetting `junit-jupiter-params` — `@ParameterizedTest` won't compile.
- Using `static` on a `@Nested` class — JUnit silently skips its tests.
- Comparing doubles with `.isEqualTo` — use `.isEqualTo(x, within(0.001))`.
- `Thread.sleep` in tests — flaky. Inject a `Clock`.
- Asserting on every field in an API test — overfits, breaks on harmless changes.

## Adding more exercises

The skeleton scales — add a new package under `exercises/` and a matching
test under `src/test/...`. Some good additions from the suggestion list:

- `JsonPathExtractor` — walk a JSON blob, find values by path
- `RetryWithBackoff` — generic retry helper, test with FakeClock
- `AnagramGrouper` — group anagrams from a list
- `DirectoryDiffer` — compare two file trees by hash
