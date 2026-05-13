package com.github.mayconr.transaction.service.exception;

public class ExchangeRateTooOldException extends RuntimeException {
    public ExchangeRateTooOldException(String message) {
        super(message);
    }
}
