package com.github.mayconr.transaction.service.exception;

import com.github.mayconr.transaction.service.model.IdempotencyStatus;
import com.github.mayconr.transaction.service.model.Transaction;
import lombok.Getter;

@Getter
public class LockUnavailableException extends RuntimeException {

    private final IdempotencyStatus status;
    private Transaction transaction;

    public LockUnavailableException(String message, IdempotencyStatus status) {
        super(message);
        this.status = status;
    }

}
