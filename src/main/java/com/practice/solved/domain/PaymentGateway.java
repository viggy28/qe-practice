package com.practice.solved.domain;

/** External payment service. In tests, this is mocked. */
public interface PaymentGateway {
    Receipt charge(String customerId, double amount);
}
