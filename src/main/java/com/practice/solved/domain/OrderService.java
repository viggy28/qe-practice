package com.practice.solved.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Places orders by calling the payment gateway, with retry on transient failures.
 *
 * <p>Note: Clock is injected so tests can verify backoff without real sleeps.
 * In production a real Clock is passed; in tests a mock advances time on demand.
 */
public class OrderService {

    private static final int MAX_ATTEMPTS = 3;

    private final PaymentGateway gateway;
    private final Clock clock;

    public OrderService(PaymentGateway gateway, Clock clock) {
        this.gateway = gateway;
        this.clock = clock;
    }

    public Receipt placeOrder(String customerId, double amount) {
        TransientException last = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                Instant start = clock.instant();
                Receipt receipt = gateway.charge(customerId, amount);
                Duration elapsed = Duration.between(start, clock.instant());
                // elapsed could be logged; we just call clock to demonstrate injection
                return receipt;
            } catch (TransientException e) {
                last = e;
                // In real code: sleep with backoff. In tests with a mock Clock,
                // we'd advance the clock here rather than Thread.sleep.
            }
        }
        throw new OrderFailedException(
            "payment failed after " + MAX_ATTEMPTS + " attempts", last);
    }
}
