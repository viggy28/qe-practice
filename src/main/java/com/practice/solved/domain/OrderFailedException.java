package com.practice.solved.domain;

/** Indicates the order could not be placed after exhausting retries. */
public class OrderFailedException extends RuntimeException {
    public OrderFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
