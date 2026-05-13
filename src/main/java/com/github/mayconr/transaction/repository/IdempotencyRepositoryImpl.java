package com.github.mayconr.transaction.repository;

import com.github.mayconr.transaction.repository.entity.IdempotencyEntity;
import com.github.mayconr.transaction.repository.exception.IdempotencyNotAvailableException;
import com.github.mayconr.transaction.service.model.IdempotencyStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class IdempotencyRepositoryImpl implements IdempotencyRepository{

    private final JdbcTemplate jdbcTemplate;
    private final EntityManager entityManager;

    @Override
    public Optional<IdempotencyEntity> findByIdempotencyKey(UUID idempotencyKey) {
        return Optional.ofNullable(entityManager.find(IdempotencyEntity.class, idempotencyKey));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void tryInsert(UUID idempotencyKey, String hash) {
        try {
            jdbcTemplate.update("""
                INSERT INTO transaction_idempotency (
                    idempotency_key,
                    status,
                    created_at,
                    request_hash
                )
                VALUES (?, ?, ?, ?)
            """,
                idempotencyKey,
                IdempotencyStatus.PROCESSING.name(),
                Timestamp.from(Instant.now()),
                hash
            );
        } catch (DuplicateKeyException e) {
            throw new IdempotencyNotAvailableException(idempotencyKey);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void markFailed(UUID idempotencyKey) {
        int updated = jdbcTemplate.update("""
            UPDATE transaction_idempotency
            SET status = ?,
                processed_at = ?
            WHERE idempotency_key = ?
        """,
            IdempotencyStatus.FAILED.name(),
            Timestamp.from(Instant.now()),
            idempotencyKey
        );

        if (updated == 0) {
            throw new IllegalStateException("Unable to find idempotency key");
        }
    }

    @Override
    public void markSuccess(UUID idempotencyKey, UUID transactionId) {
        var entity = entityManager.find(IdempotencyEntity.class, idempotencyKey);

        if (entity == null) {
            throw new IllegalStateException("Unable to find idempotency key");
        }

        entity.setStatus(IdempotencyStatus.SUCCESS);
        entity.setTransactionId(transactionId);
        entity.setProcessedAt(Instant.now());
    }
}
