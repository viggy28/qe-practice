package com.practice.exercises.concurrent;

import java.time.Clock;

/**
 * EXERCISE 5 — Concurrency-flavored: thread-safe token bucket rate limiter
 *
 * <p>Implement a token bucket rate limiter. The bucket has a maximum capacity
 * and refills at a steady rate. {@code tryAcquire()} returns true if a token
 * was available (consumed), false otherwise.
 *
 * <p>Why this matters for QE: classic problem where tests must:
 *   - Use an injected Clock so they don't rely on Thread.sleep
 *   - Verify thread safety under contention
 *   - Cover boundary cases (capacity, refill at exact boundaries)
 *
 * <p>Example: capacity=5, refillPerSecond=10
 *   - Initial: 5 tokens. 5 immediate tryAcquire() return true, 6th returns false.
 *   - After 100ms (with mock clock): 1 more token available.
 *
 * <p>Stretch: implement {@code tryAcquire(int n)} for bulk acquisition.
 */
public class RateLimiter {

    public RateLimiter(int capacity, double refillPerSecond, Clock clock) {
        // TODO: implement constructor
        throw new UnsupportedOperationException("not yet implemented");
    }

    public boolean tryAcquire() {
        // TODO: implement (must be thread-safe)
        throw new UnsupportedOperationException("not yet implemented");
    }
}
