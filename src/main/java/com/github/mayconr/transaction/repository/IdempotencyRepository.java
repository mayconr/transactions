package com.github.mayconr.transaction.repository;

import com.github.mayconr.transaction.repository.entity.IdempotencyEntity;

import java.util.Optional;
import java.util.UUID;

public interface IdempotencyRepository {

    Optional<IdempotencyEntity> findByIdempotencyKey(UUID idempotencyKey);

    void tryInsert(UUID idempotencyKey, String hash);

    void markSuccess(UUID idempotencyKey, UUID transactionId);

    void markFailed(UUID idempotencyKey);
}
