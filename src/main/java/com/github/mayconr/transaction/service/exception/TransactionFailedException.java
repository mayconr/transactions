package com.github.mayconr.transaction.service.exception;

public class TransactionFailedException extends RuntimeException {
    public TransactionFailedException(String message, Exception cause) {
        super(message, cause);
    }
}
