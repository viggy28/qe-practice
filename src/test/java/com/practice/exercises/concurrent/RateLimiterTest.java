package com.practice.exercises.concurrent;

import org.junit.jupiter.api.*;

import java.time.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.*;

@DisplayName("RateLimiter")
class RateLimiterTest {

    /**
     * Mutable mock clock you control from the test. This is the senior-level
     * pattern: never test rate limiters with Thread.sleep — flaky and slow.
     */
    static class FakeClock extends Clock {
        Instant now;
        FakeClock(Instant start) { this.now = start; }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
        void advance(Duration d) { now = now.plus(d); }
    }

    FakeClock clock;

    @BeforeEach
    void setUp() {
        clock = new FakeClock(Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    @DisplayName("Allows up to capacity immediately, then refuses")
    void allowsCapacityThenRefuses() {
        RateLimiter limiter = new RateLimiter(5, 10.0, clock);

        for (int i = 0; i < 5; i++) {
            assertThat(limiter.tryAcquire()).as("acquire %d", i).isTrue();
        }
        assertThat(limiter.tryAcquire()).isFalse();
    }

    @Test
    @DisplayName("Refills tokens as clock advances")
    void refillsOverTime() {
        RateLimiter limiter = new RateLimiter(5, 10.0, clock);  // 10/sec = 1 per 100ms

        // Drain the bucket
        for (int i = 0; i < 5; i++) limiter.tryAcquire();
        assertThat(limiter.tryAcquire()).isFalse();

        // 100ms later: 1 token available
        clock.advance(Duration.ofMillis(100));
        assertThat(limiter.tryAcquire()).isTrue();
        assertThat(limiter.tryAcquire()).isFalse();
    }

    @Test
    @DisplayName("Does not over-fill beyond capacity")
    void capsAtCapacity() {
        RateLimiter limiter = new RateLimiter(5, 10.0, clock);

        // Wait long enough to refill 100 tokens — should still cap at 5
        clock.advance(Duration.ofSeconds(10));
        for (int i = 0; i < 5; i++) {
            assertThat(limiter.tryAcquire()).isTrue();
        }
        assertThat(limiter.tryAcquire()).isFalse();
    }

    @Test
    @DisplayName("Is thread-safe under contention")
    void threadSafe() throws Exception {
        RateLimiter limiter = new RateLimiter(100, 0, clock);  // no refill
        AtomicInteger granted = new AtomicInteger();

        int threads = 10;
        int attemptsPerThread = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);

        for (int t = 0; t < threads; t++) {
            pool.submit(() -> {
                start.await();
                for (int i = 0; i < attemptsPerThread; i++) {
                    if (limiter.tryAcquire()) granted.incrementAndGet();
                }
                return null;
            });
        }
        start.countDown();
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);

        // Despite 500 attempts across 10 threads, exactly 100 should succeed
        assertThat(granted.get()).isEqualTo(100);
    }
}
