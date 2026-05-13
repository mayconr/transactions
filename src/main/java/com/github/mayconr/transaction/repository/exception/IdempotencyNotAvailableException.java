package com.github.mayconr.transaction.repository.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
@Getter
public class IdempotencyNotAvailableException extends RuntimeException {
    private final UUID idempotencyKey;
}
