package com.practice.solved.domain;

/** Indicates a temporary failure that's worth retrying. */
public class TransientException extends RuntimeException {
    public TransientException(String message) {
        super(message);
    }
}
